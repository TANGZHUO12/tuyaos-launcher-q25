package com.tuyaos.launcher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuyaos.launcher.data.AppFolder
import com.tuyaos.launcher.data.InstalledApp
import com.tuyaos.launcher.ui.theme.LocalTuyaPalette
import java.util.UUID

/** Q25 3.5寸屏专属应用库：4 列宽裕网格 + 更大图标与搜索框 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppDrawerOverlay(
    apps: List<InstalledApp>,
    dockPackages: List<String>,
    dockMaxUserApps: Int,
    folders: List<AppFolder>,
    onLaunchApp: (String) -> Unit,
    onToggleDockPin: (String) -> Unit,
    onCreateFolder: (AppFolder) -> Unit,
    onUpdateFolder: (AppFolder) -> Unit,
    onDeleteFolder: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onClose: () -> Unit
) {
    val palette = LocalTuyaPalette.current
    var query by remember { mutableStateOf("") }
    var selectedFolderId by remember { mutableStateOf<String?>(null) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }

    val activeFolder = folders.firstOrNull { it.id == selectedFolderId }

    val visibleApps = remember(apps, query, activeFolder) {
        val base = if (activeFolder != null) {
            apps.filter { it.packageName in activeFolder.packages }
        } else apps
        val q = query.trim().lowercase()
        if (q.isEmpty()) base
        else base.filter {
            it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.inkPrimary.copy(alpha = 0.24f))
            .clickable(onClick = onClose)
            .padding(top = 48.dp, bottom = 12.dp, start = 14.dp, end = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .clickable(enabled = false) {},
            color = palette.surfaceCard,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, palette.inkBorder.copy(alpha = 0.82f)),
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "应用库 (${visibleApps.size})",
                        color = palette.inkPrimary,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.inkPrimary.copy(alpha = 0.06f))
                            .border(1.dp, palette.divider, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (query.isEmpty()) {
                            Text("搜索应用…", color = palette.inkSecondary, fontSize = 12.sp)
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = TextStyle(color = palette.inkPrimary, fontSize = 13.sp),
                            cursorBrush = SolidColor(palette.accentCobalt),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    SmallGraffitiChip("关闭", palette.accentCoral, onClose)
                }

                Spacer(Modifier.height(10.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        FilterTagChip(
                            text = "全部应用",
                            selected = selectedFolderId == null,
                            onClick = { selectedFolderId = null }
                        )
                    }
                    items(folders, key = { it.id }) { folder ->
                        var fMenu by remember(folder.id) { mutableStateOf(false) }
                        Box {
                            FilterTagChip(
                                text = "${folder.name} (${folder.packages.size})",
                                selected = selectedFolderId == folder.id,
                                onClick = { selectedFolderId = folder.id },
                                onLongClick = { fMenu = true }
                            )
                            DropdownMenu(
                                expanded = fMenu,
                                onDismissRequest = { fMenu = false },
                                modifier = Modifier.background(palette.surfaceCard)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("删除分组「${folder.name}」", color = palette.accentCoral, fontSize = 13.sp) },
                                    onClick = {
                                        fMenu = false
                                        if (selectedFolderId == folder.id) selectedFolderId = null
                                        onDeleteFolder(folder.id)
                                    }
                                )
                            }
                        }
                    }
                    item {
                        SmallGraffitiChip("+ 分组", palette.accentMustard) {
                            showCreateFolderDialog = true
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Q25 3.5寸屏：4 列宽裕应用网格
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(visibleApps, key = { it.packageName }) { app ->
                        var menuOpen by remember(app.packageName) { mutableStateOf(false) }
                        val isPinned = app.packageName in dockPackages
                        Box(contentAlignment = Alignment.TopCenter) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .combinedClickable(
                                        onClick = {
                                            onLaunchApp(app.packageName)
                                            onClose()
                                        },
                                        onLongClick = { menuOpen = true }
                                    )
                                    .padding(vertical = 6.dp, horizontal = 3.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(modifier = Modifier.size(50.dp), contentAlignment = Alignment.Center) {
                                    if (app.icon != null) {
                                        Image(
                                            bitmap = app.icon,
                                            contentDescription = app.label,
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(RoundedCornerShape(11.dp))
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(RoundedCornerShape(11.dp))
                                                .background(palette.accentCobalt.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(app.label.take(1), color = palette.inkPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    if (isPinned) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(palette.accentCobalt)
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text("D", color = palette.surfaceElevated, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(5.dp))
                                Text(
                                    text = app.label,
                                    color = palette.inkPrimary,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }

                            DropdownMenu(
                                expanded = menuOpen,
                                onDismissRequest = { menuOpen = false },
                                modifier = Modifier.background(palette.surfaceCard)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("打开 ${app.label}", color = palette.inkPrimary, fontSize = 13.sp) },
                                    onClick = { menuOpen = false; onLaunchApp(app.packageName); onClose() }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (isPinned) "从右侧 Dock 移除"
                                            else if (dockPackages.size >= dockMaxUserApps) "固定到右侧 Dock（替换末尾项）"
                                            else "固定到右侧 Dock",
                                            color = palette.accentCobalt,
                                            fontSize = 13.sp
                                        )
                                    },
                                    onClick = { menuOpen = false; onToggleDockPin(app.packageName) }
                                )
                                folders.forEach { f ->
                                    val inFolder = app.packageName in f.packages
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                if (inFolder) "移出分组「${f.name}」" else "加入分组「${f.name}」",
                                                color = palette.inkPrimary,
                                                fontSize = 12.sp
                                            )
                                        },
                                        onClick = {
                                            menuOpen = false
                                            val updated = if (inFolder) {
                                                f.copy(packages = f.packages - app.packageName)
                                            } else {
                                                f.copy(packages = (f.packages + app.packageName).distinct())
                                            }
                                            onUpdateFolder(updated)
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("系统应用详情", color = palette.inkSecondary, fontSize = 12.sp) },
                                    onClick = { menuOpen = false; onOpenAppInfo(app.packageName) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateFolderDialog) {
        TextInputDialog(
            title = "新建涂鸦OS 独立分组",
            initial = "",
            placeholder = "例如：办公 / 阅读 / 社交",
            onDismiss = { showCreateFolderDialog = false },
            onConfirm = { name ->
                showCreateFolderDialog = false
                onCreateFolder(
                    AppFolder(
                        id = UUID.randomUUID().toString().take(8),
                        name = name,
                        packages = emptyList()
                    )
                )
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FilterTagChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {}
) {
    val palette = LocalTuyaPalette.current
    Surface(
        color = if (selected) palette.inkPrimary else palette.inkPrimary.copy(alpha = 0.06f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (selected) palette.inkPrimary else palette.divider),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Text(
            text = text,
            color = if (selected) palette.paperBg else palette.inkPrimary,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.5.dp)
        )
    }
}
