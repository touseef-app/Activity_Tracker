package com.weatec.weatecportalv3.core.utils

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation


interface Validator<T> {
    fun validate(value: T): ValidationResult
    val maxLength: Int? get() = null
    val minLength: Int? get() = null

}

data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null
)

class UrlValidator() : Validator<String> {
    override fun validate(value: String): ValidationResult {
        // A simple regex for URL validation (http, https, ftp)
        val regex = Regex(
            "^(https?|ftp)://[\\w\\-]+(\\.[\\w\\-]+)+(:\\d+)?(/\\S*)?$",
            RegexOption.IGNORE_CASE
        )
        return if (regex.matches(value)) {
            ValidationResult(true)
        } else {
            ValidationResult(false, "Invalid URL")
        }
    }
}

class ScoreValidator(val min: Double = -50000.0, val max: Double = 50000.0) : Validator<String> {
    override fun validate(value: String): ValidationResult {
        if (value.isBlank()) {
            return ValidationResult(false, "Score is required")
        }

        val number = value.toDoubleOrNull()
        if (number == null) {
            return ValidationResult(false, "Score must be a valid number")
        }

        if (number !in min..max) {
            return ValidationResult(false, "Score must be between ${min} and ${max}")
        }

        return ValidationResult(true)
    }
}

class NumberValidator(private val fieldName: String, val isNullable: Boolean = true) : Validator<String> {
    override fun validate(value: String): ValidationResult {
        if (value.isEmpty() && isNullable) {
            return ValidationResult(true)
        }

        val number = value.toDoubleOrNull()
        if (number == null) {
            return ValidationResult(false, "$fieldName must be a valid number")
        }

        return ValidationResult(true)
    }
}

class IntValidator(private val fieldName: String, val isNullable: Boolean = true) : Validator<String> {
    override fun validate(value: String): ValidationResult {
        if (value.isEmpty() && isNullable) {
            return ValidationResult(true)
        }

        val number = value.toLongOrNull()
        if (number == null) {
            return ValidationResult(false, "$fieldName must be a valid integer")
        }

        return ValidationResult(true)
    }
}

class PresetCommentValidator() : Validator<String> {
    override fun validate(value: String): ValidationResult {
        return if (value.length >= minLength) {
            ValidationResult(true)
        } else {
            ValidationResult(false, "Please enter 3 letters or words atleast")
        }
    }

    override val minLength: Int
        get() = 3
}


class EmailValidator(val isNullable: Boolean = false) : Validator<String> {
    override fun validate(value: String): ValidationResult {
        if (value.isEmpty() && isNullable) {
           return ValidationResult(true)
        }
        val regex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$")
        return if (regex.matches(value)) {
            ValidationResult(true)
        } else {
            ValidationResult(false, "Invalid email")
        }
    }
}

class PhoneValidator(val isNullable: Boolean = false) : Validator<String> {
    override fun validate(value: String): ValidationResult {
        if (value.isEmpty() && isNullable) {
            return ValidationResult(true)
        }
        val digits = value.filter { it.isDigit() }
        return if (digits.length == maxLength) {
            ValidationResult(true)
        } else {
            ValidationResult(false, "Invalid Number")
        }
    }

    override val maxLength: Int
        get() = 10
}

class ZipCodeValidator(val isNullable: Boolean = true) : Validator<String> {
    override fun validate(value: String): ValidationResult {
        if (value.isEmpty() && isNullable) {
            return ValidationResult(true)
        }
        val digits = value.filter { it.isDigit() }
        return if (digits.length == maxLength) {
            ValidationResult(true)
        } else {
            ValidationResult(false, "Invalid ZipCode")
        }
    }

    override val maxLength: Int
        get() = 5
}

class NotEmptyValidator(private val fieldName: String) : Validator<String> {
    override fun validate(value: String): ValidationResult {
        return if (value.isNotBlank()) {
            ValidationResult(true)
        } else {
            ValidationResult(false, "$fieldName is required")
        }
    }
}

class MinimumCharacterValidator(private val characterCount: Int, private val errorMessage: String) : Validator<String> {
    override fun validate(value: String): ValidationResult {
        return if (value.length >= characterCount) {
            ValidationResult(true)
        } else {
            ValidationResult(false, errorMessage)
        }
    }
}

class PasswordValidator(
    private val isNullable: Boolean = false,
    private val fieldName: String = "Password") : Validator<String> {

    override fun validate(value: String): ValidationResult {
        // null / empty handling
        if (value.isEmpty()) {
            return if (isNullable) {
                ValidationResult(true)
            } else {
                ValidationResult(false, "$fieldName is required")
            }
        }

        val trimmedValue = value.trim()

        if (trimmedValue.length < 8) {
            return ValidationResult(
                false,
                "$fieldName must be at least 8 characters"
            )
        }

        if (!trimmedValue.any { it.isUpperCase() }) {
            return ValidationResult(
                false,
                "$fieldName must contain at least one uppercase letter"
            )
        }

        if (!trimmedValue.any { it.isDigit() }) {
            return ValidationResult(
                false,
                "$fieldName must contain at least one number"
            )
        }

        // at least one special character
        if (!trimmedValue.any { !it.isLetterOrDigit() }) {
            return ValidationResult(
                false,
                "$fieldName must contain at least one special character"
            )
        }

        return ValidationResult(true)
    }

}

class ConfirmPasswordValidator(/*private val isNullable: Boolean = false,*/ private val passWord: String, ) : Validator<String> {
    override fun validate(value: String): ValidationResult {
        return if ( /*(isNullable || value.isNotBlank()) && */value == passWord) {
            ValidationResult(true)
        } else {
            ValidationResult(false, "Password and Confirm Password should match")
        }
    }
}

class AtLeastOneRequiredValidator(private val fieldName: String, private val otherValue: String, private val otherFieldName: String) : Validator<String> {
    override fun validate(value: String): ValidationResult {
        return if (value.isNotEmpty() || otherValue.isNotEmpty()) {
            ValidationResult(true)
        } else {
            ValidationResult(false, "select at least one from $fieldName or $otherFieldName")
        }
    }
}

class OtpValidator : Validator<String> {
    override fun validate(value: String): ValidationResult {
        return if (value.length == 5) {
            ValidationResult(true)
        } else {
            ValidationResult(false, "Please enter 5 digits OTP")
        }
    }
}


/*class MultiValueDropDownValidator<T>(private val fieldName: String) : Validator<List<T>> {
    override fun validate(value: List<T>): ValidationResult {
        return if (value.isNotEmpty()) {
            ValidationResult(true)
        } else {
            ValidationResult(false, "$fieldName is required")
        }
    }
}*/
class DropDownValidator<T>(private val fieldName: String) : Validator<T> {
    override fun validate(value: T): ValidationResult {
        return if (value != null) {
            ValidationResult(true)
        } else {
            ValidationResult(false, "$fieldName is required")
        }
    }
}
class DropDownAtLeastOneRequiredValidator<T>(private val fieldName: String, private val otherValue: Any?,private val otherFieldName: String) : Validator<T> {
    override fun validate(value: T): ValidationResult {
        return if (value != null || otherValue != null) {
            ValidationResult(true)
        } else {
            ValidationResult(false, "select at least one from $fieldName or $otherFieldName")
        }
    }
}

fun formatPhoneNumber(digits: String): String {
    return when (digits.length) {
        in 1..3 -> "(${digits}"
        in 4..6 -> "(${digits.substring(0, 3)})${digits.substring(3)}"
        in 7..10 -> "(${digits.substring(0, 3)})${digits.substring(3, 6)}-${digits.substring(6)}"
        else -> digits
    }
}

fun unformatPhoneNumber(formatted: String): String {
    return formatted.filter { it.isDigit() }
}

class PhoneNumberVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = text.text.take(10).filter { it.isDigit() }
        val formatted = formatPhoneNumber(trimmed)

        // Define offset map for cursor position
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val digits = trimmed.take(offset)
                return formatPhoneNumber(digits).length
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clean = trimmed
                val result =
                    clean.indices.firstOrNull { formatPhoneNumber(clean.take(it)).length >= offset }
                return result ?: clean.length
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}