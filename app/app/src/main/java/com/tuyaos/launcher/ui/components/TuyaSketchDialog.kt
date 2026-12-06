package com.tuyaos.launcher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tuyaos.launcher.ui.theme.LocalTuyaPalette

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
/** Q25 3.5寸屏专属涂鸦风弹窗：手绘描边 + 更大输入框与操作按钮热区 */
@Composable
fun TuyaSketchDialog(
    title: String,
    onDismiss: () -> Unit,
    actions: @Composable RowScope.() -> Unit,
    /** 点遮罩是否关闭弹窗。从「点击/双击」触发的弹窗要传 false：同一次手势的残余点击会落在遮罩上，把弹窗一开就关掉 */
    dismissOnOutsideClick: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalTuyaPalette.current
    val headerBg = if (palette.isDark) Color(0xFF2B3038) else Color(0xFFF6F3EC)
    val bodyBg = if (palette.isDark) Color(0xFF23272F) else Color(0xFFFDFBF7)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x52101317))
                .clickable(enabled = dismissOnOutsideClick, onClick = onDismiss)
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .imePadding(),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(min = 300.dp, max = 420.dp)
                    .fillMaxWidth()
                    .clickable(enabled = false) {},
                color = bodyBg,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.6.dp, palette.inkBorder.copy(alpha = 0.88f)),
                shadowElevation = 12.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(headerBg)
                            .padding(horizontal = 13.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Box(Modifier.size(5.5.dp).clip(CircleShape).background(palette.accentCoral))
                            Box(Modifier.size(5.5.dp).clip(CircleShape).background(palette.accentMustard))
                            Box(Modifier.size(5.5.dp).clip(CircleShape).background(palette.accentMint))
                            Box(Modifier.size(5.5.dp).clip(CircleShape).background(palette.accentCobalt))
                        }
                        Text(
                            text = title,
                            color = palette.inkPrimary,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.2.dp)
                            .background(palette.divider)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        content = content
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                        content = actions
                    )
                }
            }
        }
    }
}

@Composable
fun TuyaSketchTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalTuyaPalette.current
    val inputBg = if (palette.isDark) Color(0xFF1C1F24) else Color.White

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(inputBg)
            .border(1.3.dp, palette.inkBorder.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                color = palette.inkSecondary.copy(alpha = 0.65f),
                fontSize = 13.sp
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(
                color = palette.inkPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            ),
            cursorBrush = SolidColor(palette.accentCobalt),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun TuyaDialogActionButton(
    text: String,
    accent: Color? = null,
    filled: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalTuyaPalette.current
    val bg = when {
        filled && accent != null -> accent
        accent != null -> accent.copy(alpha = 0.16f)
        else -> palette.inkPrimary.copy(alpha = 0.06f)
    }
    val borderColor = when {
        accent != null -> accent.copy(alpha = 0.8f)
        else -> palette.divider
    }
    val fg = when {
        filled && accent != null -> Color.White
        else -> palette.inkPrimary
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.1.dp, borderColor, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = fg,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold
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
    accent: Color,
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
