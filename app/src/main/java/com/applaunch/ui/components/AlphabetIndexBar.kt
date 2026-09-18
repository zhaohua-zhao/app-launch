package com.applaunch.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
 * 右侧垂直字母索引条：A~Z + #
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
    // 记录是否正在触摸，用于视觉反馈
    var isPressed by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isPressed) Color(0x33000000) else Color.Transparent)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .pointerInput(letters) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        val change: PointerInputChange = event.changes.firstOrNull() ?: continue
                        val y = change.position.y
                        val letter = getLetterAtPosition(letters, y, size.height.toFloat())

                        when {
                            change.pressed && change.previousPressed -> {
                                // 滑动中
                                isPressed = true
                                onPressedChanged(true)
                                if (letter != null) onLetterSelected(letter)
                            }
                            change.pressed && !change.previousPressed -> {
                                // 按下
                                isPressed = true
                                onPressedChanged(true)
                                if (letter != null) onLetterSelected(letter)
                            }
                            !change.pressed && change.previousPressed -> {
                                // 抬起
                                isPressed = false
                                onPressedChanged(false)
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
                    .size(width = 18.dp, height = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter,
                    fontSize = if (isSelected) 12.sp else 10.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) Color(0xFF1976D2) else Color(0xFF666666)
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
