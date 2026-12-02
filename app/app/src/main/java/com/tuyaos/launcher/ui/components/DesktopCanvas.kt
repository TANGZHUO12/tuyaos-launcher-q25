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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuyaos.launcher.R
import com.tuyaos.launcher.data.DesktopItem
import com.tuyaos.launcher.data.DesktopRepository
import com.tuyaos.launcher.ui.theme.LocalTuyaPalette
import java.io.File

/**
 * Q25 3.5寸屏专属文件桌面：
 * - 3 列规范网格自动整理对齐（3.5寸小屏上 3 列每格宽裕、图标 58dp 清晰极好按）
 * - 直接存放真实文件夹与真实文件（/storage/emulated/0/TuyaOS/Desktop），兼容快捷方式
 * - 底部三枚高频按钮适度放大热区，手指点按精准不误触
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DesktopCanvas(
    items: List<DesktopItem>,
    onOpenFolder: (String) -> Unit,
    onOpenFile: (DesktopItem) -> Unit,
    onOpenFileExternal: (DesktopItem) -> Unit,
    onCreateFolder: (String) -> Unit,
    onCreateDocument: (String, String) -> Unit,
    onOpenFinderToAdd: () -> Unit,
    onRenameItem: (DesktopItem, String) -> Unit,
    onRemoveItem: (DesktopItem, Boolean) -> Unit,
    onMoveItem: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTuyaPalette.current
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var showCreateDocDialog by remember { mutableStateOf(false) }
    var renamingItem by remember { mutableStateOf<DesktopItem?>(null) }
    var desktopBlankMenu by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .combinedClickable(
                interactionSource = null,
                indication = null,
                onClick = {},
                onLongClick = { desktopBlankMenu = true }
            )
            .padding(horizontal = 6.dp, vertical = 8.dp)
    ) {
        if (items.isNotEmpty()) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 48.dp),
                contentPadding = PaddingValues(6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                itemsIndexed(items, key = { _, it -> it.id }) { index, item ->
                    var itemMenuOpen by remember(item.id) { mutableStateOf(false) }
                    val isEditableDoc = remember(item.path, item.isDirectory) {
                        !item.isDirectory && DesktopRepository.isEditableTextFile(File(item.path))
                    }
                    Box(contentAlignment = Alignment.TopCenter) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(13.dp))
                                .combinedClickable(
                                    onClick = {
                                        if (item.isDirectory) onOpenFolder(item.path)
                                        else onOpenFile(item)
                                    },
                                    onLongClick = { itemMenuOpen = true }
                                )
                                .padding(vertical = 7.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(modifier = Modifier.size(62.dp), contentAlignment = Alignment.Center) {
                                Image(
                                    painter = painterResource(
                                        if (item.isDirectory) R.drawable.ic_tuya_folder else R.drawable.ic_tuya_file
                                    ),
                                    contentDescription = item.name,
                                    modifier = Modifier.size(58.dp)
                                )
                                if (item.isShortcut) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(palette.accentCobalt)
                                            .border(1.3.dp, palette.surfaceCard, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("↗", color = palette.surfaceElevated, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (!item.isDirectory && item.extension.isNotEmpty()) {
                                    val extBg = when (item.extension) {
                                        "md", "markdown" -> palette.accentCobalt
                                        "txt" -> palette.accentMint
                                        else -> palette.inkPrimary.copy(alpha = 0.82f)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(extBg)
                                            .padding(horizontal = 4.dp, vertical = 1.5.dp)
                                    ) {
                                        Text(
                                            text = item.extension.take(4).uppercase(),
                                            color = palette.paperBg,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(5.dp))
                            Surface(
                                color = palette.surfaceBar.copy(alpha = 0.82f),
                                shape = RoundedCornerShape(7.dp)
                            ) {
                                Text(
                                    text = item.name,
                                    color = if (item.exists) palette.inkPrimary else palette.accentCoral,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 14.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = itemMenuOpen,
                            onDismissRequest = { itemMenuOpen = false },
                            modifier = Modifier.background(palette.surfaceCard)
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        when {
                                            item.isDirectory -> "在访达中打开"
                                            isEditableDoc -> "浮窗预览 / 批注"
                                            else -> "打开文件"
                                        },
                                        color = palette.inkPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = if (isEditableDoc) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    itemMenuOpen = false
                                    if (item.isDirectory) onOpenFolder(item.path) else onOpenFile(item)
                                }
                            )
                            if (isEditableDoc) {
                                DropdownMenuItem(
                                    text = { Text("用其他应用打开", color = palette.inkSecondary, fontSize = 12.sp) },
                                    onClick = { itemMenuOpen = false; onOpenFileExternal(item) }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("重命名", color = palette.inkPrimary, fontSize = 13.sp) },
                                onClick = { itemMenuOpen = false; renamingItem = item }
                            )
                            if (index > 0) {
                                DropdownMenuItem(
                                    text = { Text("前移一格", color = palette.inkSecondary, fontSize = 12.sp) },
                                    onClick = { itemMenuOpen = false; onMoveItem(index, index - 1) }
                                )
                            }
                            if (index < items.lastIndex) {
                                DropdownMenuItem(
                                    text = { Text("后移一格", color = palette.inkSecondary, fontSize = 12.sp) },
                                    onClick = { itemMenuOpen = false; onMoveItem(index, index + 1) }
                                )
                            }
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (item.isShortcut) "移除快捷方式" else "删除",
                                        color = palette.accentCoral,
                                        fontSize = 13.sp
                                    )
                                },
                                onClick = {
                                    itemMenuOpen = false
                                    onRemoveItem(item, !item.isShortcut)
                                }
                            )
                        }
                    }
                }
            }
        }

        // 底部三枚高频按钮：Q25 小屏适度放大点击热区
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SmallGraffitiChip("+ 文件夹", palette.accentMustard) { showCreateFolderDialog = true }
            SmallGraffitiChip("+ 文档", palette.accentMint) { showCreateDocDialog = true }
            SmallGraffitiChip("从访达添加", palette.accentCobalt) { onOpenFinderToAdd() }
        }

        Box(modifier = Modifier.align(Alignment.Center)) {
            DropdownMenu(
                expanded = desktopBlankMenu,
                onDismissRequest = { desktopBlankMenu = false },
                modifier = Modifier.background(palette.surfaceCard)
            ) {
                DropdownMenuItem(
                    text = { Text("新建文件夹", color = palette.inkPrimary, fontSize = 13.sp) },
                    onClick = { desktopBlankMenu = false; showCreateFolderDialog = true }
                )
                DropdownMenuItem(
                    text = { Text("新建文档 (.md / .txt)", color = palette.accentMint, fontSize = 13.sp) },
                    onClick = { desktopBlankMenu = false; showCreateDocDialog = true }
                )
                DropdownMenuItem(
                    text = { Text("从访达添加真实文件", color = palette.accentCobalt, fontSize = 13.sp) },
                    onClick = { desktopBlankMenu = false; onOpenFinderToAdd() }
                )
            }
        }
    }

    if (showCreateFolderDialog) {
        TextInputDialog(
            title = "新建文件夹",
            initial = "",
            placeholder = "输入文件夹名称",
            onDismiss = { showCreateFolderDialog = false },
            onConfirm = { name ->
                showCreateFolderDialog = false
                onCreateFolder(name)
            }
        )
    }

    if (showCreateDocDialog) {
        CreateDocDialog(
            onDismiss = { showCreateDocDialog = false },
            onConfirm = { name, ext ->
                showCreateDocDialog = false
                onCreateDocument(name, ext)
            }
        )
    }

    renamingItem?.let { target ->
        TextInputDialog(
            title = "重命名",
            initial = target.name,
            placeholder = "输入新名称",
            onDismiss = { renamingItem = null },
            onConfirm = { newName ->
                renamingItem = null
                onRenameItem(target, newName)
            }
        )
    }
}

@Composable
fun CreateDocDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, ext: String) -> Unit
) {
    val palette = LocalTuyaPalette.current
    var name by remember { mutableStateOf("") }
    var ext by remember { mutableStateOf("md") }

    TuyaSketchDialog(
        title = "新建文档",
        onDismiss = onDismiss,
        actions = {
            TuyaDialogActionButton("取消", onClick = onDismiss)
            Spacer(Modifier.width(10.dp))
            TuyaDialogActionButton(
                text = "创建并打开",
                accent = palette.accentCobalt,
                filled = true,
                onClick = { if (name.isNotBlank()) onConfirm(name.trim(), ext) }
            )
        }
    ) {
        TuyaSketchTextField(
            value = name,
            onValueChange = { name = it },
            placeholder = "例如：读书笔记"
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("md" to "Markdown (.md)", "txt" to "纯文本 (.txt)").forEach { (value, label) ->
                val selected = ext == value
                val accent = if (value == "md") palette.accentCobalt else palette.accentMint
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) accent.copy(alpha = 0.22f) else palette.inkPrimary.copy(alpha = 0.05f))
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) accent else palette.divider,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { ext = value }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = label,
                        color = palette.inkPrimary,
                        fontSize = 12.5.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun SmallGraffitiChip(
    text: String,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    val palette = LocalTuyaPalette.current
    Surface(
        color = palette.surfaceBar,
        shape = RoundedCornerShape(11.dp),
        border = BorderStroke(1.2.dp, palette.inkBorder.copy(alpha = 0.65f)),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.5.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = text,
                color = palette.inkPrimary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TextInputDialog(
    title: String,
    initial: String,
    placeholder: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val palette = LocalTuyaPalette.current
    var text by remember(initial) { mutableStateOf(initial) }

    TuyaSketchDialog(
        title = title,
        onDismiss = onDismiss,
        actions = {
            TuyaDialogActionButton("取消", onClick = onDismiss)
            Spacer(Modifier.width(10.dp))
            TuyaDialogActionButton(
                text = "确定",
                accent = palette.accentCobalt,
                filled = true,
                onClick = { if (text.isNotBlank()) onConfirm(text.trim()) }
            )
        }
    ) {
        TuyaSketchTextField(
            value = text,
            onValueChange = { text = it },
            placeholder = placeholder
        )
    }
}
