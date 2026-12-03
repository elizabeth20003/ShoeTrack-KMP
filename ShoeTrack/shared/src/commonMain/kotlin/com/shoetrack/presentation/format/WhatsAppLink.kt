package com.shoetrack.presentation.format

import com.shoetrack.domain.validation.PhoneNumberRules

private const val COLOMBIA_CODE = "57"
private const val HEX_DIGITS = "0123456789ABCDEF"
private const val BYTE_MASK = 0xFF
private const val NIBBLE_BITS = 4
private const val NIBBLE_MASK = 0xF
private const val UNRESERVED_MARKS = "-._~"

/** A wa.me link that opens a WhatsApp chat with [phone] and [message] already typed, or null when [phone] is not a valid mobile. */
fun whatsAppLink(phone: String, message: String): String? {
    val digits = PhoneNumberRules.normalize(phone)
    if (digits.isEmpty() || !PhoneNumberRules.isValid(digits)) return null
    return "https://wa.me/$COLOMBIA_CODE$digits?text=${message.percentEncoded()}"
}

private fun String.percentEncoded(): String {
    val out = StringBuilder()
    for (byte in encodeToByteArray()) {
        val value = byte.toInt() and BYTE_MASK
        val char = value.toChar()
        if (char in 'A'..'Z' || char in 'a'..'z' || char in '0'..'9' || char in UNRESERVED_MARKS) {
            out.append(char)
        } else {
            out.append('%').append(HEX_DIGITS[value shr NIBBLE_BITS]).append(HEX_DIGITS[value and NIBBLE_MASK])
        }
    }
    return out.toString()
}
