package com.applaunch.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.applaunch.data.AppInfo
import com.applaunch.ui.components.AppItem
import com.applaunch.ui.components.AlphabetIndexBar
import com.applaunch.viewmodel.AppLauncherViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 应用启动器主页面
 * 包含：应用列表 + 右侧字母索引条 + 选中字母气泡 + 长按快捷菜单
 * @param onAppLaunched 成功启动其他应用后的回调（用于关闭自身）
 */
@Composable
fun AppLauncherScreen(
    viewModel: AppLauncherViewModel,
    onAppLaunched: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    // 复用一个 Repository 实例用于异步加载图标
    val iconRepository = remember(context) { com.applaunch.data.AppRepository(context) }

    // 字母索引集合
    val allLetters = remember { ('A'..'Z').map { it.toString() } + "#" }

    // 列表滚动状态
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // 当前选中的字母（用于索引条高亮和气泡显示）
    var selectedLetter by remember { mutableStateOf<String?>(null) }
    // 左右索引条的触摸状态
    var leftPressed by remember { mutableStateOf(false) }
    var rightPressed by remember { mutableStateOf(false) }
    val indexBarPressed = leftPressed || rightPressed
    // 长按菜单状态
    var menuApp by remember { mutableStateOf<AppInfo?>(null) }
    // 气泡显示控制
    var showBubble by remember { mutableStateOf(false) }

    // 将应用列表展开为带分组头的扁平列表，并记录每个首字母对应的列表下标
    val groupedItems = remember(uiState.apps) {
        buildGroupedItems(uiState.apps)
    }
    val letterIndexMap = remember(groupedItems) {
        buildLetterIndexMap(groupedItems)
    }

    // 记录上一次显示气泡的字母，避免同一字母重复弹出
    var lastBubbleLetter by remember { mutableStateOf<String?>(null) }

    // 监听列表滚动，同步高亮当前可见的首字母，并在字母变化时弹出气泡
    LaunchedEffect(listState) {
        snapshotFlow {
            val firstVisible = listState.firstVisibleItemIndex
            if (firstVisible < groupedItems.size) {
                when (val item = groupedItems[firstVisible]) {
                    is ListItem.Header -> item.letter
                    is ListItem.AppEntry -> item.app.firstLetter
                }
            } else null
        }.collect { letter ->
            // 仅在用户未操作索引条时同步，避免与用户手动选择冲突
            if (!indexBarPressed) {
                selectedLetter = letter
                // 左侧滑动时，字母发生变化则弹出气泡提示
                if (letter != null && letter != lastBubbleLetter) {
                    lastBubbleLetter = letter
                    showBubble = true
                    // 短暂显示后自动隐藏
                    launch {
                        delay(600)
                        // 若期间没有新的字母变化，则隐藏气泡
                        if (lastBubbleLetter == letter) {
                            showBubble = false
                        }
                    }
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // 主内容区
        when {
            uiState.isLoading -> {
                LoadingView()
            }
            uiState.error != null -> {
                ErrorView(
                    message = uiState.error!!,
                    onRetry = { viewModel.loadApps() }
                )
            }
            else -> {
                Row(modifier = Modifier.fillMaxSize()) {
                    // 左侧字母索引条（功能与右侧相同）
                    AlphabetIndexBar(
                        letters = allLetters,
                        selectedLetter = selectedLetter,
                        onLetterSelected = { letter ->
                            selectedLetter = letter
                            showBubble = true
                            val targetIndex = letterIndexMap[letter]
                            if (targetIndex != null) {
                                scope.launch { listState.scrollToItem(targetIndex) }
                            }
                        },
                        onPressedChanged = { pressed ->
                            leftPressed = pressed
                            if (!pressed) {
                                scope.launch {
                                    delay(300)
                                    showBubble = false
                                }
                            }
                        },
                        modifier = Modifier
                            .width(30.dp)
                            .fillMaxSize()
                    )

                    // 应用列表
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    ) {
                        items(groupedItems, key = { it.key }) { item ->
                            when (item) {
                                is ListItem.Header -> SectionHeader(letter = item.letter)
                                is ListItem.AppEntry -> AppItem(
                                    appName = item.app.appName,
                                    packageName = item.app.packageName,
                                    initialIcon = item.app.icon,
                                    onLoadIcon = { pkg -> iconRepository.loadIcon(pkg) },
                                    onClick = {
                                        if (viewModel.launchApp(item.app.packageName)) {
                                            onAppLaunched()
                                        } else {
                                            android.widget.Toast.makeText(
                                                context,
                                                "无法启动该应用",
                                                android.widget.Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    onLongClick = { menuApp = item.app }
                                )
                            }
                        }
                    }

                    // 右侧字母索引条（内部处理点击+滑动手势）
                    AlphabetIndexBar(
                        letters = allLetters,
                        selectedLetter = selectedLetter,
                        onLetterSelected = { letter ->
                            selectedLetter = letter
                            showBubble = true
                            val targetIndex = letterIndexMap[letter]
                            if (targetIndex != null) {
                                scope.launch { listState.scrollToItem(targetIndex) }
                            }
                        },
                        onPressedChanged = { pressed ->
                            rightPressed = pressed
                            if (!pressed) {
                                scope.launch {
                                    delay(300)
                                    showBubble = false
                                }
                            }
                        },
                        modifier = Modifier
                            .width(30.dp)
                            .fillMaxSize()
                    )
                }

                // 选中字母提示气泡
                if (showBubble && selectedLetter != null) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.95f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = selectedLetter!!,
                                color = Color.White,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 长按弹出的快捷菜单
        menuApp?.let { app ->
            AppPopupMenu(
                app = app,
                onDismiss = { menuApp = null },
                onAppInfo = {
                    menuApp = null
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", app.packageName, null)
                    }
                    context.startActivity(intent)
                },
                onUninstall = {
                    menuApp = null
                    val intent = Intent(Intent.ACTION_UNINSTALL_PACKAGE).apply {
                        data = Uri.fromParts("package", app.packageName, null)
                    }
                    context.startActivity(intent)
                }
            )
        }
    }
}

/**
 * 分组头：显示首字母
 */
@Composable
private fun SectionHeader(letter: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = letter,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

/**
 * 加载中视图
 */
@Composable
private fun LoadingView() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "正在加载应用列表…",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp
            )
        }
    }
}

/**
 * 错误/空状态视图
 */
@Composable
private fun ErrorView(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                message,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(onClick = onRetry) {
                Text("重试")
            }
        }
    }
}

/**
 * 长按快捷菜单
 */
@Composable
private fun AppPopupMenu(
    app: AppInfo,
    onDismiss: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    DropdownMenu(
        expanded = true,
        onDismissRequest = onDismiss
    ) {
        DropdownMenuItem(
            text = { Text("应用信息") },
            onClick = onAppInfo
        )
        DropdownMenuItem(
            text = { Text("卸载") },
            onClick = onUninstall
        )
    }
}

/**
 * 列表项类型：分组头 或 应用条目
 */
sealed class ListItem {
    abstract val key: String

    data class Header(val letter: String) : ListItem() {
        override val key = "header_$letter"
    }

    data class AppEntry(val app: AppInfo) : ListItem() {
        override val key = "app_${app.packageName}"
    }
}

/**
 * 将应用列表展开为带分组头的扁平列表
 */
private fun buildGroupedItems(apps: List<AppInfo>): List<ListItem> {
    val result = mutableListOf<ListItem>()
    var currentLetter: String? = null
    for (app in apps) {
        if (app.firstLetter != currentLetter) {
            currentLetter = app.firstLetter
            result.add(ListItem.Header(currentLetter))
        }
        result.add(ListItem.AppEntry(app))
    }
    return result
}

/**
 * 构建首字母 -> 列表下标的映射，用于索引条跳转
 */
private fun buildLetterIndexMap(items: List<ListItem>): Map<String, Int> {
    val map = mutableMapOf<String, Int>()
    items.forEachIndexed { index, item ->
        if (item is ListItem.Header) {
            map.putIfAbsent(item.letter, index)
        }
    }
    return map
}
