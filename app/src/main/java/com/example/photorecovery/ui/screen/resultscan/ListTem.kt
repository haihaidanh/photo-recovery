package com.example.photorecovery.ui.screen.resultscan

import androidx.compose.runtime.Immutable
import com.example.photorecovery.data.model.RecoverableFile
import java.time.LocalDate

sealed interface ListItem {
    val key: String

    @Immutable
    data class Header(val date: LocalDate, val label: String, val count: Int) : ListItem {
        override val key get() = "H:$date"
    }

    @Immutable
    data class Photo(val file: RecoverableFile, val selected: Boolean) : ListItem {
        override val key get() = "P:${file.id}"
    }
}