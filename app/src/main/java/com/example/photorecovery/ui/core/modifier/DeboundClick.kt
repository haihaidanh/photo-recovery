package com.example.animal_ringtone.ui.core.modifier

import android.os.SystemClock
import androidx.compose.foundation.clickable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed

fun Modifier.debouncedClickable(
    debounceTime: Long = 500L,
    onClick: () -> Unit
): Modifier = composed {

    var lastClickTime by remember {
        mutableLongStateOf(0L)
    }

    clickable {
        val currentTime = SystemClock.elapsedRealtime()

        if (currentTime - lastClickTime > debounceTime) {
            lastClickTime = currentTime
            onClick()
        }
    }
}