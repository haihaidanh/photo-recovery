package com.example.photorecovery.utils

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.example.photorecovery.R

object AppUtils {
    fun fontInterMediumHelper(): FontFamily {
        return FontFamily(
            Font(R.font.inter_medium)
        )
    }

    fun fontInterBoldHelper(): FontFamily {
        return FontFamily(
            Font(R.font.inter_bold)
        )
    }

    fun fontInterSemiBoldHelper(): FontFamily {
        return FontFamily(
            Font(R.font.inter_semibold)
        )
    }

    fun bytesToGB(bytes: Long): String {
        return "%.2f".format(bytes / 1_000_000_000.0)
    }
}