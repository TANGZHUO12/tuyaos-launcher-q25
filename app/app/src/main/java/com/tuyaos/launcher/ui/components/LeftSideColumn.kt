package com.tuyaos.launcher.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.tuyaos.launcher.data.InstalledApp
import com.tuyaos.launcher.data.TombstoneEntry
import com.tuyaos.launcher.ui.theme.LocalTuyaPalette
import kotlin.math.abs
import kotlin.math.exp

/** 左栏「工作生活」区里的内置小应用（不是安装的 App，直接长在启动器里） */
data class BuiltInApp(
    val id: String,
    val label: String,
    val iconRes: Int
)

/** 与右侧 Dock 相同的手指滑过放大曲线 */
private fun magnifyScale(pointerY: Float, centerY: Float?, radiusPx: Float): Float {
    if (pointerY.isNaN() || centerY == null) return 1.0f
    val d = abs(pointerY - centerY)
    if (d > radiusPx * 1.4f) return 1.0f
    val n = d / radiusPx
    return 1.0f + 0.32f * exp(-2.2f * n * n)
}

/**
 * Q25 左侧竖栏（纯触屏精调），宽 68dp 与右侧 Dock 严格等宽，上下两段约 1:4：
 * - 上段短：「工作生活」内置应用区，暂时只有「备忘录」
 * - 下段长：「最近访问」，无数量上限，上下滑动查看，保留手指滑过向右鱼眼放大
 */
@Composable
fun LeftSideColumn(
    builtInApps: List<BuiltInApp>,
    recentEntries: List<TombstoneEntry>,
    appLookup: (String) -> InstalledApp?,
    onOpenBuiltIn: (BuiltInApp) -> Unit,
    onLaunchApp: (String) -> Unit,
    onDismissEntry: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(68.dp)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        WorkLifePanel(
            builtInApps = builtInApps,
            onOpenBuiltIn = onOpenBuiltIn,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
        RecentPanel(
            entries = recentEntries,
            appLookup = appLookup,
            onLaunchApp = onLaunchApp,
            onDismissEntry = onDismissEntry,
            onOpenAppInfo = onOpenAppInfo,
            onClearAll = onClearAll,
            modifier = Modifier
                .fillMaxWidth()
                .weight(4f)
        )
    }
}

@Composable
private fun LeftBarSurface(modifier: Modifier, content: @Composable () -> Unit) {
    val palette = LocalTuyaPalette.current
    Surface(
        modifier = modifier,
        color = palette.surfaceBar,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.3.dp, palette.inkBorder.copy(alpha = 0.72f)),
        shadowElevation = 4.dp
    ) {
        content()
    }
}

@Composable
private fun WorkLifePanel(
    builtInApps: List<BuiltInApp>,
    onOpenBuiltIn: (BuiltInApp) -> Unit,
    modifier: Modifier
) {
    val palette = LocalTuyaPalette.current
    LeftBarSurface(modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "工作生活",
                color = palette.inkSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                modifier = Modifier.padding(bottom = 5.dp)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                builtInApps.forEach { app ->
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenBuiltIn(app) }
                            .padding(horizontal = 2.dp, vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(app.iconRes),
                            contentDescription = app.label,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(1.dp))
                        Text(
                            text = app.label,
                            color = palette.inkPrimary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RecentPanel(
    entries: List<TombstoneEntry>,
    appLookup: (String) -> InstalledApp?,
    onLaunchApp: (String) -> Unit,
    onDismissEntry: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier
) {
    val palette = LocalTuyaPalette.current
    val density = LocalDensity.current
    val radiusPx = with(density) { 88.dp.toPx() }

    // 手指滑过放大：用面板在窗口里的实际位置把本地 Y 换算成根坐标
    var pointerRootY by remember { mutableFloatStateOf(Float.NaN) }
    var panelRootTop by remember { mutableFloatStateOf(0f) }

    LeftBarSurface(
        modifier = modifier
            .onGloballyPositioned { coords -> panelRootTop = coords.positionInRoot().y }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        when (event.type) {
                            PointerEventType.Enter, PointerEventType.Move -> {
                                val localY = event.changes.firstOrNull()?.position?.y
                                if (localY != null) pointerRootY = panelRootTop + localY
                            }
                            PointerEventType.Exit, PointerEventType.Release -> pointerRootY = Float.NaN
                            else -> Unit
                        }
                    }
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "最近访问",
                color = palette.inkSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                modifier = Modifier.padding(bottom = 5.dp)
            )

            if (entries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "空",
                        color = palette.inkSecondary.copy(alpha = 0.55f),
                        fontSize = 11.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(entries, key = { it.packageName }) { entry ->
                        val app = appLookup(entry.packageName)
                        if (app != null) {
                            var menuOpen by remember(entry.packageName) { mutableStateOf(false) }

                            Box {
                                // 每个图标自己算离手指的距离 → 高斯放大（LazyColumn 懒加载，滚出屏幕的不参与）
                                var myCenterY by remember(entry.packageName) { mutableStateOf<Float?>(null) }
                                val scale by animateFloatAsState(
                                    targetValue = magnifyScale(pointerRootY, myCenterY, radiusPx),
                                    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
                                    label = "recentScale_${entry.packageName}"
                                )

                                Box(
                                    modifier = Modifier
                                        .zIndex(if (scale > 1.05f) scale else 0f)
                                        .onGloballyPositioned { coords ->
                                            val pos = coords.positionInRoot()
                                            myCenterY = pos.y + coords.size.height * 0.5f
                                        }
                                        .graphicsLayer {
                                            scaleX = scale
                                            scaleY = scale
                                            // 左侧栏放大后向右推，与右侧 Dock 向左推对称
                                            translationX = (scale - 1f) * 26f
                                        }
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .combinedClickable(
                                            onClick = { onLaunchApp(entry.packageName) },
                                            onLongClick = { menuOpen = true }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (app.icon != null) {
                                        Image(
                                            bitmap = app.icon,
                                            contentDescription = app.label,
                                            modifier = Modifier
                                                .size(41.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(41.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(palette.accentMustard.copy(alpha = 0.25f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                app.label.take(1),
                                                color = palette.inkPrimary,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                DropdownMenu(
                                    expanded = menuOpen,
                                    onDismissRequest = { menuOpen = false },
                                    modifier = Modifier.background(palette.surfaceCard)
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("切回 ${app.label}", color = palette.inkPrimary, fontSize = 13.sp) },
                                        onClick = { menuOpen = false; onLaunchApp(entry.packageName) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("从最近访问移除", color = palette.accentCoral, fontSize = 13.sp) },
                                        onClick = { menuOpen = false; onDismissEntry(entry.packageName) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("应用详情 / 强停", color = palette.inkSecondary, fontSize = 12.sp) },
                                        onClick = { menuOpen = false; onOpenAppInfo(entry.packageName) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("清空全部最近访问", color = palette.inkSecondary, fontSize = 12.sp) },
                                        onClick = { menuOpen = false; onClearAll() }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 底部数量徽标
            Text(
                text = "${entries.size}",
                color = palette.inkSecondary.copy(alpha = 0.75f),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 3.dp)
            )
        }
    }
}
