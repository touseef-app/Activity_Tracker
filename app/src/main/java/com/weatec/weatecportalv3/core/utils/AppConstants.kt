package com.weatec.weatecportalv3.core.utils

import androidx.compose.ui.graphics.Color
import com.weatec.weatecportalv3.core.domain.state.AppState

object AppConstants {

    // NETWORK
    const val AUTHORIZATION = "AUTHORIZATION"
    const val BEARER = "Bearer"
    const val PER_PAGE = 50
    const val DASH_BOARD_PER_PAGE_COMMENT = 10

    const val DATE_DISPLAY_FORMAT = "MM-dd-yyyy hh:mm a"
}

enum class SideBorder {
    TOP,
    BOTTOM,
    NONE
}

enum class FlagColor(val color: Color) {
    GREEN(Color(0xFF008000)),
    RED(Color.Red),
    ORANGE(Color(0xFFFFA500)), // orange hex
    GRAY(Color.Gray);

    companion object {
        fun fromString(value: String?): FlagColor? {
            return FlagColor.entries.find { it.name.equals(value, ignoreCase = true) }
        }

        fun fromScore(value: String?): FlagColor? {
            val sc = value?.toDoubleOrNull() ?: 0.0

            val levels = AppState.refLevels ?: emptyList()
            for (level in levels) {
                val start = level.startValue?.toDoubleOrNull()
                val end = level.endValue?.toDoubleOrNull()

                if (start != null && end != null) {
                    if ( start <= sc && sc <= end) {
                        return FlagColor.entries.find {
                            it.name.equals(
                                level.levelDisplayCd,
                                ignoreCase = true
                            )
                        }
                    }
                }
            }
            return GRAY
//            val color = when (sc) {
//                in -50000..474 -> GREEN
//                in 475..749 -> GRAY
//                in 750..999 -> ORANGE
//                in 1000..50000 -> RED
//                else -> null
//            }
//            return color
        }
    }
}