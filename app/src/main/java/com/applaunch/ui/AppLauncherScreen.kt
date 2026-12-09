package com.applaunch.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.applaunch.data.AppInfo
import com.applaunch.data.AppRepository
import com.applaunch.data.AppSettings
import com.applaunch.data.DisplayMode
import com.applaunch.data.RecentAppInfo
import com.applaunch.ui.components.AppActionMenu
import com.applaunch.ui.components.AppGridItem
import com.applaunch.ui.components.AppItem
import com.applaunch.ui.components.AlphabetIndexBar
import com.applaunch.ui.components.LetterBubble
import com.applaunch.ui.theme.AppShapes
import com.applaunch.ui.theme.LocalAppColors
import com.applaunch.ui.theme.OceanPalettes
import com.applaunch.viewmodel.AppLauncherViewModel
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
    currentPaletteId: String = OceanPalettes.DEFAULT_ID,
    onPaletteSelected: (String) -> Unit = {},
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
    // 气泡仅由按压状态派生：无 delay / 定时器 / 滚动弹泡
    val bubbleVisible = indexBarPressed && selectedLetter != null
    // 长按菜单状态
    var menuApp by remember { mutableStateOf<AppInfo?>(null) }

    // 长按菜单打开时加载该应用的 shortcuts，关闭时清空
    LaunchedEffect(menuApp?.packageName) {
        val pkg = menuApp?.packageName
        if (pkg != null) viewModel.loadShortcuts(pkg) else viewModel.clearShortcuts()
    }

    // 应用长按快捷菜单：菜单锚定在对应的应用项上
    val renderAppMenu: @Composable (AppInfo, DpOffset) -> Unit = { app, offset ->
        AppActionMenu(
            appName = app.appName,
            packageName = app.packageName,
            expanded = menuApp?.packageName == app.packageName,
            shortcuts = uiState.shortcuts,
            isShortcutsLoading = uiState.isShortcutsLoading,
            onShortcutClick = { shortcut ->
                menuApp = null
                if (!viewModel.launchShortcut(shortcut)) {
                    if (viewModel.launchApp(app.packageName)) onAppLaunched()
                    else android.widget.Toast.makeText(
                        context,
                        "无法打开该快捷方式",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                } else {
                    onAppLaunched()
                }
            },
            onDismiss = { menuApp = null },
            onLaunch = {
                menuApp = null
                if (viewModel.launchApp(app.packageName)) onAppLaunched()
            },
            onAppInfo = {
                menuApp = null
                openAppInfo(context, app.packageName)
            },
            onUninstall = {
                menuApp = null
                uninstallApp(context, app.packageName)
            },
            onShare = {
                menuApp = null
                shareApp(context, app)
            },
            onCopyPackage = {
                menuApp = null
                copyPackageName(context, app.packageName)
            },
            offset = offset
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        // 双侧骨架：每侧 40dp，Wc = maxWidth - 80dp（maxWidth 已是浮窗宽，不再乘 0.9）
        val gridColumns = if (displayMode == DisplayMode.GRID) {
            AppLauncherLayout.gridColumns(maxWidth)
        } else 1
        // 滑轨可用高度：顶部页面指示器 48dp + 底部留白 24dp
        val railHeight = maxHeight - 48.dp - 24.dp
        val tier = AppLauncherLayout.railTier(railHeight)
        val slot = AppLauncherLayout.railSlot(tier, railHeight)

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

        // 滚动联动 effect 只绑定 listState，列表数据/触摸状态通过 updatedState 读取最新值，
        // 避免切换模式或分组头显隐后 effect 内仍使用旧的列表与按下状态
        val latestDisplayItems by rememberUpdatedState(displayItems)
        val latestIndexBarPressed by rememberUpdatedState(indexBarPressed)

        // 监听列表滚动：仅在未按压滑轨时同步当前可见首字母的高亮，不弹泡、不触发滚动
        LaunchedEffect(listState) {
            snapshotFlow {
                val items = latestDisplayItems
                val firstVisible = listState.firstVisibleItemIndex
                if (firstVisible < items.size) {
                    letterOf(items[firstVisible])
                } else null
            }.collect { letter ->
                if (!latestIndexBarPressed) {
                    selectedLetter = letter
                }
            }
        }

        // 顶部页面切换指示器（全部应用 / 近期应用）
        PageIndicator(
            currentPage = pagerState.currentPage,
            onPageSelected = { index ->
                scope.launch { pagerState.animateScrollToPage(index) }
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 0.dp)
        )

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
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 48.dp, bottom = 24.dp)
                    ) {
                        // 左侧字母索引条（40dp 骨架，命中区 32dp）
                        AlphabetIndexBar(
                            letters = allLetters,
                            selected = selectedLetter,
                            enabled = true,
                            slot = slot,
                            tier = tier,
                            onPreview = { letter ->
                                if (letter != null) selectedLetter = letter
                            },
                            onCommit = { letter ->
                                letterIndexMap[letter]?.let { target ->
                                    scope.launch { listState.scrollToItem(target) }
                                }
                            },
                            onPressChange = { leftPressed = it },
                            modifier = Modifier
                                .width(AppLauncherLayout.railWidth)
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
                                        onLongClick = { menuApp = item.app },
                                        menu = { renderAppMenu(item.app, DpOffset(8.dp, 56.dp)) }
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
                                                        modifier = Modifier.fillMaxWidth(),
                                                        menu = { renderAppMenu(app, DpOffset(8.dp, 88.dp)) }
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

                        // 右侧字母索引条（40dp 骨架，命中区 32dp）
                        AlphabetIndexBar(
                            letters = allLetters,
                            selected = selectedLetter,
                            enabled = true,
                            slot = slot,
                            tier = tier,
                            onPreview = { letter ->
                                if (letter != null) selectedLetter = letter
                            },
                            onCommit = { letter ->
                                letterIndexMap[letter]?.let { target ->
                                    scope.launch { listState.scrollToItem(target) }
                                }
                            },
                            onPressChange = { rightPressed = it },
                            modifier = Modifier
                                .width(AppLauncherLayout.railWidth)
                                .fillMaxSize()
                        )
                    }

                    // 选中字母提示气泡：仅按压期间显示，抬手即隐（P1 瞬时显隐）
                    val bubbleLetter = selectedLetter
                    if (bubbleVisible && bubbleLetter != null) {
                        LetterBubble(
                            letter = bubbleLetter,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }

            // 右上角设置按钮
            SettingsButton(
                displayMode = displayMode,
                showAppName = showAppName,
                showSectionHeader = showSectionHeader,
                currentPaletteId = currentPaletteId,
                menuExpanded = showSettingsMenu,
                onMenuExpandedChange = { showSettingsMenu = it },
                onPaletteSelected = onPaletteSelected,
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
                    menu = { app -> renderAppMenu(app, DpOffset(8.dp, 56.dp)) },
                    onRequestUsageAccess = { openUsageAccessSettings(context) },
                    slot = slot,
                    tier = tier,
                    letters = allLetters,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

/**
 * 顶部页面切换指示器：胶囊内两个可点击标签，高亮当前页并可切页。
 */
@Composable
private fun PageIndicator(
    currentPage: Int,
    onPageSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val colors = LocalAppColors.current
    val shape = RoundedCornerShape(AppShapes.extraLarge)
    Row(
        modifier = modifier
            .zIndex(1f)
            .then(
                if (isDark) Modifier
                else Modifier.shadow(elevation = 2.dp, shape = shape)
            )
            .clip(shape)
            .background(colors.card)
            .border(1.dp, colors.outlineVariant, shape)
            .padding(horizontal = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val pages = listOf(
            "全部" to "全部应用",
            "近期" to "近期应用"
        )
        pages.forEachIndexed { index, (label, description) ->
            val selected = index == currentPage
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (selected) colors.accent.primaryContainer else Color.Transparent
                    )
                    .semantics {
                        role = Role.Tab
                        contentDescription = description
                        stateDescription = if (selected) "已选中" else "未选中"
                    }
                    .clickable { onPageSelected(index) }
                    .padding(horizontal = 16.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                    color = if (selected) colors.accent.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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
    menu: @Composable (AppInfo) -> Unit,
    onRequestUsageAccess: () -> Unit,
    slot: Dp,
    tier: RailTier,
    letters: List<String>,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Row(modifier = modifier.fillMaxSize()) {
        // 近期页也保留两条滑轨：enabled=false，视觉存在但绝不消费事件
        AlphabetIndexBar(
            letters = letters,
            selected = null,
            enabled = false,
            slot = slot,
            tier = tier,
            onPreview = {},
            onCommit = {},
            onPressChange = {},
            modifier = Modifier
                .width(AppLauncherLayout.railWidth)
                .fillMaxHeight()
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(start = 12.dp, end = 12.dp, top = 52.dp, bottom = 16.dp)
        ) {
        Text(
            text = "近期应用",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "近 30 天 · 按使用频率排序",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (!usageAccessGranted) {
            val isDark = isSystemInDarkTheme()
            val tipShape = RoundedCornerShape(14.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isDark) Modifier
                        else Modifier.shadow(elevation = 3.dp, shape = tipShape)
                    )
                    .clip(tipShape)
                    .background(colors.card)
                    .border(1.dp, colors.outlineVariant, tipShape)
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
                        onLongClick = { onLongClick(recent.app) },
                        menu = { menu(recent.app) }
                    )
                }
            }
        }

        val layoutDirection = LocalLayoutDirection.current
        val backHint = if (layoutDirection == LayoutDirection.Rtl) {
            "向左滑动返回全部应用"
        } else {
            "向右滑动返回全部应用"
        }
        Text(
            text = backHint,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 8.dp)
        )
        }
        AlphabetIndexBar(
            letters = letters,
            selected = null,
            enabled = false,
            slot = slot,
            tier = tier,
            onPreview = {},
            onCommit = {},
            onPressChange = {},
            modifier = Modifier
                .width(AppLauncherLayout.railWidth)
                .fillMaxHeight()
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
    currentPaletteId: String,
    menuExpanded: Boolean,
    onMenuExpandedChange: (Boolean) -> Unit,
    onPaletteSelected: (String) -> Unit,
    onModeSelected: (DisplayMode) -> Unit,
    onShowNameChanged: (Boolean) -> Unit,
    onShowHeaderChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        val isDark = isSystemInDarkTheme()
        // 二级子菜单状态：false 显示主设置，true 显示强调色列表
        var showPaletteSubmenu by remember { mutableStateOf(false) }
        val colors = LocalAppColors.current
        val iconColor = MaterialTheme.colorScheme.onSurface
        val iconBase = colors.cardAlt
        Box(
            modifier = Modifier
                .size(38.dp)
                .then(
                    if (isDark) Modifier
                    else Modifier.shadow(elevation = 2.dp, shape = CircleShape)
                )
                .clip(CircleShape)
                .background(colors.card)
                .border(1.dp, colors.outlineVariant, CircleShape)
                .clickable { onMenuExpandedChange(true) },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(20.dp)) {
                val w = size.width
                val h = size.height
                val strokeWidth = w * 0.09f
                val rows = listOf(0.28f, 0.50f, 0.72f)
                val knobX = listOf(0.62f, 0.38f, 0.56f)
                rows.forEachIndexed { index, rowY ->
                    drawLine(
                        color = iconColor,
                        start = Offset(w * 0.08f, h * rowY),
                        end = Offset(w * 0.92f, h * rowY),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = iconBase,
                        radius = w * 0.13f,
                        center = Offset(w * knobX[index], h * rowY)
                    )
                    drawCircle(
                        color = iconColor,
                        radius = w * 0.13f,
                        center = Offset(w * knobX[index], h * rowY),
                        style = Stroke(width = strokeWidth)
                    )
                }
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = {
                onMenuExpandedChange(false)
                showPaletteSubmenu = false
            },
            modifier = Modifier.heightIn(max = 460.dp)
        ) {
            if (showPaletteSubmenu) {
                // ===== 二级子菜单：强调色 =====
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "‹  返回设置",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    onClick = { showPaletteSubmenu = false }
                )
                Divider(color = colors.outlineVariant, thickness = 0.5.dp)
                OceanPalettes.all.forEach { palette ->
                    val selected = palette.id == currentPaletteId
                    DropdownMenuItem(
                        modifier = Modifier.semantics {
                            role = Role.RadioButton
                            stateDescription = if (selected) "已选中" else "未选中"
                        },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // 单色点：取该档浅色主色，彩色只出现在这一处
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(palette.light.primary)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = if (selected) "✓ ${palette.name}" else "  ${palette.name}",
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
                                )
                            }
                        },
                        onClick = {
                            onPaletteSelected(palette.id)
                            // 保持子菜单展开，方便连续对比切换效果
                        }
                    )
                }
            } else {
                // ===== 主菜单 =====
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("强调色", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${OceanPalettes.byId(currentPaletteId).name}  ›",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    onClick = { showPaletteSubmenu = true }
                )
                Divider(color = colors.outlineVariant, thickness = 0.5.dp)
                Text(
                    text = "显示模式",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
                DropdownMenuItem(
                    modifier = Modifier.semantics {
                        role = Role.RadioButton
                        stateDescription = if (displayMode == DisplayMode.LIST) "已选中" else "未选中"
                    },
                    text = {
                        Text(if (displayMode == DisplayMode.LIST) "✓ 列表模式" else "  列表模式")
                    },
                    onClick = {
                        onModeSelected(DisplayMode.LIST)
                        onMenuExpandedChange(false)
                    }
                )
                DropdownMenuItem(
                    modifier = Modifier.semantics {
                        role = Role.RadioButton
                        stateDescription = if (displayMode == DisplayMode.GRID) "已选中" else "未选中"
                    },
                    text = {
                        Text(if (displayMode == DisplayMode.GRID) "✓ 网格模式" else "  网格模式")
                    },
                    onClick = {
                        onModeSelected(DisplayMode.GRID)
                        onMenuExpandedChange(false)
                    }
                )
                Divider(color = colors.outlineVariant, thickness = 0.5.dp)
                DropdownMenuItem(
                    modifier = Modifier.semantics { role = Role.Switch },
                    text = {
                        Text(if (showAppName) "✓ 显示应用名称" else "  显示应用名称")
                    },
                    enabled = displayMode == DisplayMode.GRID,
                    onClick = { onShowNameChanged(!showAppName) }
                )
                DropdownMenuItem(
                    modifier = Modifier.semantics { role = Role.Switch },
                    text = {
                        Text(if (showSectionHeader) "✓ 显示字母分组" else "  显示字母分组")
                    },
                    onClick = { onShowHeaderChanged(!showSectionHeader) }
                )
            }
        }
    }
}

/**
 * 分组头：纯文字首字母，不使用主色竖条 / 细线 / 胶囊。
 */
@Composable
private fun SectionHeader(letter: String) {
    val colors = LocalAppColors.current
    Text(
        text = letter,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = colors.textPrimary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 8.dp)
            .heightIn(min = 24.dp)
            .semantics {
                heading()
                contentDescription = "字母 $letter"
            }
    )
}

/**
 * 加载中视图：7 个静态占位卡，形状 / 尺寸与列表卡片一致。
 * 纯静态、无 shimmer、无动画、无转圈；全部应用页与近期页共用，调用点不变。
 */
@Composable
private fun LoadingView() {
    val colors = LocalAppColors.current
    val skeletonShape = RoundedCornerShape(AppShapes.medium)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .padding(top = 48.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(7) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .clip(skeletonShape)
                    .background(colors.cardAlt)
                    .border(width = 1.dp, color = colors.outlineVariant, shape = skeletonShape)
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

/** 打开应用详情设置页 */
private fun openAppInfo(context: Context, packageName: String) {
    try {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "无法打开应用详情", Toast.LENGTH_SHORT).show()
    }
}

/** 卸载应用；系统应用或不可卸载的应用由系统给出提示 */
private fun uninstallApp(context: Context, packageName: String) {
    try {
        val intent = Intent(Intent.ACTION_UNINSTALL_PACKAGE).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "该应用无法卸载", Toast.LENGTH_SHORT).show()
    }
}

/** 分享应用名称与包名 */
private fun shareApp(context: Context, app: AppInfo) {
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, app.appName)
            putExtra(Intent.EXTRA_TEXT, "推荐应用：${app.appName}\n包名：${app.packageName}")
        }
        context.startActivity(Intent.createChooser(intent, "分享应用"))
    } catch (e: Exception) {
        Toast.makeText(context, "没有可用的分享应用", Toast.LENGTH_SHORT).show()
    }
}

/** 复制应用包名到剪贴板 */
private fun copyPackageName(context: Context, packageName: String) {
    try {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("应用包名", packageName))
        Toast.makeText(context, "已复制包名", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        Toast.makeText(context, "复制失败", Toast.LENGTH_SHORT).show()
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
