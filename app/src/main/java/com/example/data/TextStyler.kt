package com.example.data

enum class FancyStyle(val key: String, val label: String, val sample: String) {
    NORMAL("normal", "Oddiy", "Abc"),
    BOLD("bold", "Qalin", "𝐀𝐛𝐜"),
    ITALIC("italic", "Qiya", "𝐴𝑏𝑐"),
    BOLD_ITALIC("bi", "Qalin+Qiya", "𝑨𝒃𝒄"),
    SCRIPT("script", "Qo‘lyozma", "𝒜𝒷𝒸"),
    FRAKTUR("fraktur", "Gotika", "𝔄𝔟𝔠"),
    MONO("mono", "Kod", "𝙰𝚋𝚌"),
    DOUBLE("double", "Ikki chiziq", "𝔸𝕓𝕔"),
    BUBBLE("bubble", "Doira", "Ⓐⓑⓒ"),
    WIDE("wide", "Keng", "Ａｂｃ"),
    SPARKLE("sparkle", "Yaltiroq", "✦Abc✦"),
}

object TextStyler {
    fun apply(text: String, style: FancyStyle): String {
        if (text.isEmpty() || style == FancyStyle.NORMAL) return text
        if (style == FancyStyle.SPARKLE) return "✦ $text ✦"
        val sb = StringBuilder()
        for (ch in text) {
            val mapped = when (style) {
                FancyStyle.BOLD -> shiftChar(ch, 0x1D400, 0x1D41A, 0x1D7CE)
                FancyStyle.ITALIC -> shiftChar(ch, 0x1D434, 0x1D44E, null)
                FancyStyle.BOLD_ITALIC -> shiftChar(ch, 0x1D468, 0x1D482, null)
                FancyStyle.SCRIPT -> shiftChar(ch, 0x1D4D0, 0x1D4EA, null)
                FancyStyle.FRAKTUR -> shiftChar(ch, 0x1D56C, 0x1D586, null)
                FancyStyle.MONO -> shiftChar(ch, 0x1D670, 0x1D68A, 0x1D7F6)
                FancyStyle.DOUBLE -> shiftChar(ch, 0x1D538, 0x1D552, 0x1D7D8)
                FancyStyle.BUBBLE -> when (ch) {
                    in 'A'..'Z' -> String(Character.toChars(0x24B6 + (ch - 'A')))
                    in 'a'..'z' -> String(Character.toChars(0x24D0 + (ch - 'a')))
                    in '1'..'9' -> String(Character.toChars(0x2460 + (ch - '1')))
                    '0' -> "⓪"
                    else -> ch.toString()
                }
                FancyStyle.WIDE -> when (ch) {
                    in '!'..'~' -> String(Character.toChars(0xFF01 + (ch - '!')))
                    ' ' -> "　"
                    else -> ch.toString()
                }
                else -> ch.toString()
            }
            sb.append(mapped)
        }
        return sb.toString()
    }

    private fun shiftChar(ch: Char, upperBase: Int, lowerBase: Int, digitBase: Int?): String = when {
        ch in 'A'..'Z' -> String(Character.toChars(upperBase + (ch - 'A')))
        ch in 'a'..'z' -> String(Character.toChars(lowerBase + (ch - 'a')))
        digitBase != null && ch in '0'..'9' -> String(Character.toChars(digitBase + (ch - '0')))
        else -> ch.toString()
    }
}
