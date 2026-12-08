package com.applaunch.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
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
import androidx.compose.runtime.rememberUpdatedState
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
import com.applaunch.data.AppRepository
import com.applaunch.data.AppSettings
import com.applaunch.data.DisplayMode
import com.applaunch.data.RecentAppInfo
import com.applaunch.ui.components.AppGridItem
import com.applaunch.ui.components.AppItem
import com.applaunch.ui.components.AlphabetIndexBar
import com.applaunch.viewmodel.AppLauncherViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 应用启动器主页面
 * 包含：应用列表（列表/网格两种模式）+ 两侧字母索引条 + 字母气泡 + 设置菜单 + 长按快捷菜单
 * @param onAppLaunched 成功启动其他应用后的回调（用于关闭自身）
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppLauncherScreen(
    viewModel: AppLauncherViewModel,
    onAppLaunched: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    // 复用一个 Repository 实例用于异步加载图标
    val iconRepository = remember(context) { AppRepository(context) }

    // 用户设置
    val settings = remember { AppSettings(context) }
    var displayMode by remember { mutableStateOf(settings.displayMode) }
    var showAppName by remember { mutableStateOf(settings.showAppName) }
    var showSectionHeader by remember { mutableStateOf(settings.showSectionHeader) }
    var showSettingsMenu by remember { mutableStateOf(false) }

    // 字母索引集合
    val allLetters = remember { ('A'..'Z').map { it.toString() } + "#" }

    // 列表滚动状态
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // 左右滑动分页：0 = 全部应用，1 = 近期应用
    val pagerState = rememberPagerState(initialPage = 0) { 2 }
    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage == 1) viewModel.loadRecentApps()
    }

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

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        // 根据内容区宽度计算网格列数（扣除两侧索引条 60dp，每个图标格约 80dp）
        val gridColumns = if (displayMode == DisplayMode.GRID) {
            ((maxWidth - 60.dp) / 82.dp).toInt().coerceIn(2, 6)
        } else 1

        // 当前模式下展开的列表项（可根据设置过滤掉字母分组头）
        val displayItems = remember(uiState.apps, displayMode, gridColumns, showSectionHeader) {
            val raw = if (displayMode == DisplayMode.GRID) {
                buildGridItems(uiState.apps, gridColumns)
            } else {
                buildGroupedItems(uiState.apps)
            }
            if (showSectionHeader) raw else raw.filter { it !is ListItem.Header }
        }
        val letterIndexMap = remember(displayItems) {
            buildLetterIndexMap(displayItems)
        }

        // 记录上一次显示气泡的字母，避免同一字母重复弹出
        var lastBubbleLetter by remember { mutableStateOf<String?>(null) }

        // 滚动联动 effect 只绑定 listState，列表数据/触摸状态通过 updatedState 读取最新值，
        // 避免切换模式或分组头显隐后 effect 内仍使用旧的列表与按下状态
        val latestDisplayItems by rememberUpdatedState(displayItems)
        val latestIndexBarPressed by rememberUpdatedState(indexBarPressed)

        // 监听列表滚动，同步高亮当前可见的首字母，并在字母变化时弹出气泡
        LaunchedEffect(listState) {
            snapshotFlow {
                val items = latestDisplayItems
                val firstVisible = listState.firstVisibleItemIndex
                if (firstVisible < items.size) {
                    letterOf(items[firstVisible])
                } else null
            }.collect { letter ->
                // 仅在用户未操作索引条时同步，避免与用户手动选择冲突
                if (!latestIndexBarPressed) {
                    selectedLetter = letter
                    // 滑动时，字母发生变化则弹出气泡提示
                    if (letter != null && letter != lastBubbleLetter) {
                        lastBubbleLetter = letter
                        showBubble = true
                        launch {
                            delay(600)
                            if (lastBubbleLetter == letter) {
                                showBubble = false
                            }
                        }
                    }
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (page) {
                0 -> {
                    Box(modifier = Modifier.fillMaxSize()) {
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
                        // 左侧字母索引条
                        AlphabetIndexBar(
                            letters = allLetters,
                            selectedLetter = selectedLetter,
                            onLetterSelected = { letter ->
                                selectedLetter = letter
                                showBubble = true
                                letterIndexMap[letter]?.let { target ->
                                    scope.launch { listState.scrollToItem(target) }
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

                        // 应用列表（列表模式 / 网格模式）
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                        ) {
                            items(displayItems, key = { it.key }) { item ->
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
                                    is ListItem.GridRow -> {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            item.apps.forEach { app ->
                                                Box(modifier = Modifier.weight(1f)) {
                                                    AppGridItem(
                                                        appName = app.appName,
                                                        packageName = app.packageName,
                                                        initialIcon = app.icon,
                                                        showName = showAppName,
                                                        onLoadIcon = { pkg ->
                                                            iconRepository.loadIcon(pkg)
                                                        },
                                                        onClick = {
                                                            if (viewModel.launchApp(app.packageName)) {
                                                                onAppLaunched()
                                                            } else {
                                                                android.widget.Toast.makeText(
                                                                    context,
                                                                    "无法启动该应用",
                                                                    android.widget.Toast.LENGTH_SHORT
                                                                ).show()
                                                            }
                                                        },
                                                        onLongClick = { menuApp = app },
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                            }
                                            // 末尾不足一行时用空格补齐，保持格子宽度一致
                                            repeat(gridColumns - item.apps.size) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 右侧字母索引条
                        AlphabetIndexBar(
                            letters = allLetters,
                            selectedLetter = selectedLetter,
                            onLetterSelected = { letter ->
                                selectedLetter = letter
                                showBubble = true
                                letterIndexMap[letter]?.let { target ->
                                    scope.launch { listState.scrollToItem(target) }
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

            // 右上角设置按钮
            SettingsButton(
                displayMode = displayMode,
                showAppName = showAppName,
                showSectionHeader = showSectionHeader,
                menuExpanded = showSettingsMenu,
                onMenuExpandedChange = { showSettingsMenu = it },
                onModeSelected = {
                    displayMode = it
                    settings.displayMode = it
                },
                onShowNameChanged = {
                    showAppName = it
                    settings.showAppName = it
                },
                onShowHeaderChanged = {
                    showSectionHeader = it
                    settings.showSectionHeader = it
                },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    )
                }
            }
                1 -> RecentAppsPage(
                    apps = uiState.recentApps,
                    usageAccessGranted = uiState.usageAccessGranted,
                    isLoading = uiState.isRecentLoading,
                    iconRepository = iconRepository,
                    onLaunch = { packageName ->
                        if (viewModel.launchApp(packageName)) {
                            onAppLaunched()
                        } else {
                            android.widget.Toast.makeText(
                                context,
                                "无法启动该应用",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    onLongClick = { app -> menuApp = app },
                    onRequestUsageAccess = { openUsageAccessSettings(context) },
                    modifier = Modifier.fillMaxSize()
                )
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
 * 近期应用页：只显示近 30 天打开过的应用，按使用次数降序排列。
 * 左滑进入，右滑返回全部应用。
 */
@Composable
private fun RecentAppsPage(
    apps: List<RecentAppInfo>,
    usageAccessGranted: Boolean,
    isLoading: Boolean,
    iconRepository: AppRepository,
    onLaunch: (String) -> Unit,
    onLongClick: (AppInfo) -> Unit,
    onRequestUsageAccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 16.dp)
    ) {
        Text(
            text = "近期应用",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "近 30 天 · 按使用频率排序",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (!usageAccessGranted) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp)
            ) {
                Text(
                    text = "未获取使用记录权限，目前只统计从本启动器打开的应用。",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onRequestUsageAccess) {
                    Text("授予使用权限", fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        when {
            isLoading -> LoadingView()
            apps.isEmpty() -> Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "近 30 天暂无使用记录",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            else -> LazyColumn(modifier = Modifier.weight(1f)) {
                items(apps, key = { it.app.packageName }) { recent ->
                    AppItem(
                        appName = "${recent.app.appName}  ·  ${recent.useCount} 次",
                        packageName = recent.app.packageName,
                        initialIcon = recent.app.icon,
                        onLoadIcon = { packageName -> iconRepository.loadIcon(packageName) },
                        onClick = { onLaunch(recent.app.packageName) },
                        onLongClick = { onLongClick(recent.app) }
                    )
                }
            }
        }

        Text(
            text = "向右滑动返回全部应用",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 8.dp)
        )
    }
}

/** 打开系统「使用情况访问权限」设置页 */
private fun openUsageAccessSettings(context: Context) {
    val usageIntent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(usageIntent)
    } catch (e: Exception) {
        val detailIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(detailIntent)
    }
}

/**
 * 设置按钮及下拉菜单：切换列表/网格模式、控制网格下是否显示名称、是否显示字母分组行
 */
@Composable
private fun SettingsButton(
    displayMode: DisplayMode,
    showAppName: Boolean,
    showSectionHeader: Boolean,
    menuExpanded: Boolean,
    onMenuExpandedChange: (Boolean) -> Unit,
    onModeSelected: (DisplayMode) -> Unit,
    onShowNameChanged: (Boolean) -> Unit,
    onShowHeaderChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                .clickable { onMenuExpandedChange(true) },
            contentAlignment = Alignment.Center
        ) {
            Text("⚙", fontSize = 18.sp)
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { onMenuExpandedChange(false) }
        ) {
            Text(
                text = "显示模式",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            DropdownMenuItem(
                text = {
                    Text(if (displayMode == DisplayMode.LIST) "✓ 列表模式" else "  列表模式")
                },
                onClick = {
                    onModeSelected(DisplayMode.LIST)
                    onMenuExpandedChange(false)
                }
            )
            DropdownMenuItem(
                text = {
                    Text(if (displayMode == DisplayMode.GRID) "✓ 网格模式" else "  网格模式")
                },
                onClick = {
                    onModeSelected(DisplayMode.GRID)
                    onMenuExpandedChange(false)
                }
            )
            Divider()
            DropdownMenuItem(
                text = {
                    Text(if (showAppName) "✓ 显示应用名称" else "  显示应用名称")
                },
                enabled = displayMode == DisplayMode.GRID,
                onClick = { onShowNameChanged(!showAppName) }
            )
            DropdownMenuItem(
                text = {
                    Text(if (showSectionHeader) "✓ 显示字母分组" else "  显示字母分组")
                },
                onClick = { onShowHeaderChanged(!showSectionHeader) }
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
 * 列表项类型：
 * - Header：分组头
 * - AppEntry：列表模式下的单个应用
 * - GridRow：网格模式下的一行应用
 */
sealed class ListItem {
    abstract val key: String

    data class Header(val letter: String) : ListItem() {
        override val key = "header_$letter"
    }

    data class AppEntry(val app: AppInfo) : ListItem() {
        override val key = "app_${app.packageName}"
    }

    data class GridRow(val letter: String, val apps: List<AppInfo>) : ListItem() {
        override val key = "row_${letter}_${apps.firstOrNull()?.packageName}"
    }
}

/**
 * 获取列表项对应的首字母
 */
private fun letterOf(item: ListItem): String? = when (item) {
    is ListItem.Header -> item.letter
    is ListItem.AppEntry -> item.app.firstLetter
    is ListItem.GridRow -> item.letter
}

/**
 * 列表模式：展开为带分组头的扁平列表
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
 * 网格模式：每个字母分组下按列数切分成多行
 */
private fun buildGridItems(apps: List<AppInfo>, columns: Int): List<ListItem> {
    val result = mutableListOf<ListItem>()
    var currentLetter: String? = null
    val groupApps = mutableListOf<AppInfo>()

    fun flushGroup() {
        if (currentLetter != null && groupApps.isNotEmpty()) {
            groupApps.chunked(columns).forEach { rowApps ->
                result.add(ListItem.GridRow(currentLetter!!, rowApps))
            }
            groupApps.clear()
        }
    }

    for (app in apps) {
        if (app.firstLetter != currentLetter) {
            flushGroup()
            currentLetter = app.firstLetter
            result.add(ListItem.Header(currentLetter))
        }
        groupApps.add(app)
    }
    flushGroup()
    return result
}

/**
 * 构建首字母 -> 列表下标的映射，用于索引条跳转。
 * 分组头可见时定位到分组头，隐藏时定位到该字母的第一个应用。
 */
private fun buildLetterIndexMap(items: List<ListItem>): Map<String, Int> {
    val map = mutableMapOf<String, Int>()
    items.forEachIndexed { index, item ->
        letterOf(item)?.let { letter -> map.putIfAbsent(letter, index) }
    }
    return map
}
