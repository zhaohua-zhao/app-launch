package com.applaunch.util

import com.github.promeg.pinyinhelper.Pinyin

/**
 * 拼音转换工具
 * 使用 TinyPinyin 库，内置多音字词典，取常用拼音
 */
object PinyinUtil {

    /**
     * 将字符串转换为拼音（非汉字字符保留原样）
     * 例如 "微信" -> "weixin"，"Hello" -> "hello"
     */
    fun toPinyin(text: String): String {
        if (text.isEmpty()) return ""
        return try {
            Pinyin.toPinyin(text, "").lowercase()
        } catch (e: Exception) {
            text.lowercase()
        }
    }

    /**
     * 获取拼音首字母分组：A-Z 或 #
     * 非字母开头的归入 #
     */
    fun getFirstLetter(pinyin: String): String {
        if (pinyin.isEmpty()) return "#"
        val first = pinyin[0].uppercaseChar()
        return if (first in 'A'..'Z') first.toString() else "#"
    }
}
