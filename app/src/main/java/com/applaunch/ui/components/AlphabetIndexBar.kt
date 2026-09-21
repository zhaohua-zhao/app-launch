package com.applaunch.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 垂直字母索引条：A~Z + #
 * 支持点击和上下滑动，通过 onLetterSelected 回调当前选中的字母
 */
@Composable
fun AlphabetIndexBar(
    letters: List<String>,
    selectedLetter: String?,
    onLetterSelected: (String) -> Unit,
    onPressedChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var isPressed by remember { mutableStateOf(false) }

    // pointerInput 块内捕获的回调可能是旧值（切换模式/分组后映射已变化），
    // 用 rememberUpdatedState 保证手势循环中始终调用最新回调
    val currentOnLetterSelected by rememberUpdatedState(onLetterSelected)
    val currentOnPressedChanged by rememberUpdatedState(onPressedChanged)

    Column(
        modifier = modifier
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isPressed) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                else Color.Transparent
            )
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .pointerInput(letters) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        val change: PointerInputChange = event.changes.firstOrNull() ?: continue
                        val y = change.position.y
                        val letter = getLetterAtPosition(letters, y, size.height.toFloat())

                        when {
                            change.pressed && change.previousPressed -> {
                                isPressed = true
                                currentOnPressedChanged(true)
                                if (letter != null) currentOnLetterSelected(letter)
                            }
                            change.pressed && !change.previousPressed -> {
                                isPressed = true
                                currentOnPressedChanged(true)
                                if (letter != null) currentOnLetterSelected(letter)
                            }
                            !change.pressed && change.previousPressed -> {
                                isPressed = false
                                currentOnPressedChanged(false)
                            }
                        }
                        change.consume()
                    }
                }
            },
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        letters.forEach { letter ->
            val isSelected = letter == selectedLetter
            Box(
                modifier = Modifier
                    .size(width = 20.dp, height = 16.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else Color.Transparent
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter,
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * 根据 Y 坐标计算对应的字母
 */
private fun getLetterAtPosition(letters: List<String>, y: Float, totalHeight: Float): String? {
    if (letters.isEmpty() || totalHeight <= 0f) return null
    val itemHeight = totalHeight / letters.size
    val index = (y / itemHeight).toInt().coerceIn(0, letters.size - 1)
    return letters[index]
}
