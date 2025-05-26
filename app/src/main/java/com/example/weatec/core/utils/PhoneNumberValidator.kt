package com.example.weatec.core.utils

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation


fun validatePhoneNumber(input: String): Pair<String, Boolean> {
//    val digits = input.filter { it.isDigit() }
//    phone = if (digits.length <= 10) digits else phone
//    isValidPhone = phoneNumberRegex.matches(phone ?: "")
    val digits = input.filter { it.isDigit() }.take(10)
    val isValid = digits.length == 10
    return digits to isValid
}

private fun formatAsPhoneNumber(digits: String): String {
    return when (digits.length) {
        in 1..3 -> "(${digits}"
        in 4..6 -> "(${digits.substring(0, 3)})${digits.substring(3)}"
        in 7..10 -> "(${digits.substring(0, 3)})${digits.substring(3, 6)}-${digits.substring(6)}"
        else -> digits
    }
}

class PhoneNumberVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = text.text.take(10).filter { it.isDigit() }
        val formatted = formatAsPhoneNumber(trimmed)

        // Define offset map for cursor position
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val digits = trimmed.take(offset)
                return formatAsPhoneNumber(digits).length
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clean = trimmed
                val result =
                    clean.indices.firstOrNull { formatAsPhoneNumber(clean.take(it)).length >= offset }
                return result ?: clean.length
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}