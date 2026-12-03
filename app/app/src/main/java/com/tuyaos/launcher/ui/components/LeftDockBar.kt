package com.tuyaos.launcher.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.tuyaos.launcher.R
import com.tuyaos.launcher.data.InstalledApp
import com.tuyaos.launcher.ui.theme.LocalTuyaPalette
import kotlin.math.abs
import kotlin.math.exp

/**
 * Q25 右侧竖向 Dock 栏（纯触屏精调）：
 * - 宽 68dp，与左侧栏严格等宽；槽位最大 48dp（3.5寸屏手指一按就准）
 * - 保留手指滑过向左丝滑鱼眼放大（graphicsLayer 零重排）
 * - 背板高度严格跟随图标数量，常用应用 4~7 个都不会在底部留空；
 *   7 个在 3.5 寸屏上一列略放不下时，槽位按可用高度自动等比缩小，保证一列放下且不溢出
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LeftDockBar(
    dockApps: List<InstalledApp>,
    maxUserApps: Int,
    onOpenAppDrawer: () -> Unit,
    onOpenFinder: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onUnpinApp: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTuyaPalette.current
    val density = LocalDensity.current

    var pointerRootY by remember { mutableFloatStateOf(Float.NaN) }
    val itemCenterYMap = remember { mutableStateMapOf<String, Float>() }
    val radiusPx = with(density) { 88.dp.toPx() }

    val pinned = dockApps.take(maxUserApps)
    val slotCount = (2 + pinned.size).coerceAtLeast(1)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxHeight()
            .width(68.dp)
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        when (event.type) {
                            PointerEventType.Enter, PointerEventType.Move -> {
                                val localY = event.changes.firstOrNull()?.position?.y
                                if (localY != null) {
                                    pointerRootY = localY + with(density) { 50.dp.toPx() }
                                }
                            }
                            PointerEventType.Exit, PointerEventType.Release -> {
                                pointerRootY = Float.NaN
                            }
                            else -> Unit
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // 按可用高度反推槽位：背板上下内边距 16dp + 分隔条 1.5dp + 槽位之间的间距
        val spacing = 7.dp
        val fitted = ((maxHeight - 16.dp - 1.5.dp - spacing * slotCount) / slotCount).coerceAtLeast(0.dp)
        val slotSize: Dp = minOf(48.dp, fitted)

        // 背板不撑满整列：高度 = 内容高度，几个图标就多高，底部不会空出一截
        Surface(
            color = palette.surfaceBar,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.3.dp, palette.inkBorder.copy(alpha = 0.72f)),
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier.padding(vertical = 8.dp, horizontal = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing)
            ) {
                DockIconSlot(
                    slotKey = "fixed_apps",
                    label = "应用",
                    drawableRes = R.drawable.ic_tuya_apps,
                    bitmap = null,
                    slotSize = slotSize,
                    pointerRootY = pointerRootY,
                    radiusPx = radiusPx,
                    onCenterMeasured = { itemCenterYMap["fixed_apps"] = it },
                    centerY = itemCenterYMap["fixed_apps"],
                    accentDot = palette.accentCobalt,
                    onClick = onOpenAppDrawer,
                    onLongClick = onOpenSettings
                )

                DockIconSlot(
                    slotKey = "fixed_finder",
                    label = "访达",
                    drawableRes = R.drawable.ic_tuya_finder,
                    bitmap = null,
                    slotSize = slotSize,
                    pointerRootY = pointerRootY,
                    radiusPx = radiusPx,
                    onCenterMeasured = { itemCenterYMap["fixed_finder"] = it },
                    centerY = itemCenterYMap["fixed_finder"],
                    accentDot = palette.accentMint,
                    onClick = onOpenFinder,
                    onLongClick = onOpenFinder
                )

                Box(
                    modifier = Modifier
                        .width(34.dp)
                        .height(1.5.dp)
                        .clip(CircleShape)
                        .background(palette.inkBorder.copy(alpha = 0.25f))
                )

                pinned.forEach { app ->
                    var menuOpen by remember(app.packageName) { mutableStateOf(false) }
                    Box {
                        DockIconSlot(
                            slotKey = app.packageName,
                            label = app.label,
                            drawableRes = null,
                            bitmap = app.icon,
                            slotSize = slotSize,
                            pointerRootY = pointerRootY,
                            radiusPx = radiusPx,
                            onCenterMeasured = { itemCenterYMap[app.packageName] = it },
                            centerY = itemCenterYMap[app.packageName],
                            accentDot = null,
                            onClick = { onLaunchApp(app.packageName) },
                            onLongClick = { menuOpen = true }
                        )
                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false },
                            modifier = Modifier.background(palette.surfaceCard)
                        ) {
                            DropdownMenuItem(
                                text = { Text("打开 ${app.label}", color = palette.inkPrimary, fontSize = 13.sp) },
                                onClick = { menuOpen = false; onLaunchApp(app.packageName) }
                            )
                            DropdownMenuItem(
                                text = { Text("从 Dock 栏移除", color = palette.accentCoral, fontSize = 13.sp) },
                                onClick = { menuOpen = false; onUnpinApp(app.packageName) }
                            )
                            DropdownMenuItem(
                                text = { Text("应用详情", color = palette.inkSecondary, fontSize = 12.sp) },
                                onClick = { menuOpen = false; onOpenAppInfo(app.packageName) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DockIconSlot(
    slotKey: String,
    label: String,
    drawableRes: Int?,
    bitmap: ImageBitmap?,
    slotSize: Dp,
    pointerRootY: Float,
    radiusPx: Float,
    onCenterMeasured: (Float) -> Unit,
    centerY: Float?,
    accentDot: Color?,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val palette = LocalTuyaPalette.current

    val targetScale = remember(pointerRootY, centerY) {
        if (pointerRootY.isNaN() || centerY == null) {
            1.0f
        } else {
            val d = abs(pointerRootY - centerY)
            if (d > radiusPx * 1.4f) 1.0f
            else {
                val n = d / radiusPx
                1.0f + 0.32f * exp(-2.2f * n * n)
            }
        }
    }

    val animScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "dockScale_$slotKey"
    )

    // 位于屏幕右侧，放大时向左平滑推开
    val shiftLeftPx = -(animScale - 1f) * 28f

    Box(
        modifier = Modifier
            .zIndex(if (animScale > 1.05f) animScale else 0f)
            .size(slotSize)
            .onGloballyPositioned { coords ->
                val pos = coords.positionInRoot()
                onCenterMeasured(pos.y + coords.size.height * 0.5f)
            }
            .graphicsLayer {
                scaleX = animScale
                scaleY = animScale
                translationX = shiftLeftPx
            }
            .clip(RoundedCornerShape(13.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        contentAlignment = Alignment.Center
    ) {
        when {
            drawableRes != null -> {
                Image(
                    painter = painterResource(drawableRes),
                    contentDescription = label,
                    modifier = Modifier.size(slotSize - 5.dp)
                )
            }
            bitmap != null -> {
                Image(
                    bitmap = bitmap,
                    contentDescription = label,
                    modifier = Modifier
                        .size(slotSize - 6.dp)
                        .clip(RoundedCornerShape(11.dp))
                )
            }
            else -> {
                Box(
                    modifier = Modifier
                        .size(slotSize - 6.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(palette.accentCobalt.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label.take(1),
                        color = palette.inkPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (accentDot != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(width = 3.dp, height = 11.dp)
                    .clip(CircleShape)
                    .background(accentDot)
            )
        }
    }
}
