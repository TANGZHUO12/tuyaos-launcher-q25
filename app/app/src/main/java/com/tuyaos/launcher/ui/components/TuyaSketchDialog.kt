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

/** Q25 3.5寸屏专属涂鸦风弹窗：手绘描边 + 更大输入框与操作按钮热区 */
@Composable
fun TuyaSketchDialog(
    title: String,
    onDismiss: () -> Unit,
    actions: @Composable RowScope.() -> Unit,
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
                .clickable(onClick = onDismiss)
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
