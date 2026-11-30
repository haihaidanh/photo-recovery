package com.example.photorecovery.ui.viewmodel

import android.app.PendingIntent
import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.photorecovery.data.backup.MediaSyncWorker
import com.example.photorecovery.data.model.RecoverableFile
import com.example.photorecovery.data.model.ScanMode
import com.example.photorecovery.data.model.Source
import com.example.photorecovery.data.repository.BackupRepository
import com.example.photorecovery.data.repository.RecoveryRepository
import com.example.photorecovery.ui.screen.resultscan.ListItem
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class RecoveryViewModel @Inject constructor(
    private val repo: RecoveryRepository,
    private val backup: BackupRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    val items: StateFlow<List<ListItem>> = _state
        .map { buildItems(it) }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private fun buildItems(s: UiState): List<ListItem> {
        val zone = ZoneId.systemDefault()
        val fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val out = ArrayList<ListItem>()

        s.visible
            .groupBy { Instant.ofEpochMilli(it.displayDate).atZone(zone).toLocalDate() }
            .forEach { (date, files) ->
                out += ListItem.Header(date = date, label = date.format(fmt), count = files.size)
                files.forEach { out += ListItem.Photo(file = it, selected = it.id in s.selected) }
            }
        return out
    }

    data class UiState(
        val mode: ScanMode = ScanMode.IMAGE,
        val loading: Boolean = false,
        val files: List<RecoverableFile> = emptyList(),
        val filter: Source? = null,
        val selected: Set<String> = emptySet()
    ) {
        val visible: List<RecoverableFile>
            get() = if (filter == null) files else files.filter { it.source == filter }
    }

    sealed interface Event {
        data class LaunchTrashRequest(val pendingIntent: PendingIntent) : Event
        data class Message(val text: String) : Event
        data object ScanFinished : Event
    }

    private val _events = Channel<Event>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var scanJob: Job? = null

    /** Đổi loại cần quét (ảnh / video / file) rồi quét lại. */
    fun setMode(mode: ScanMode) {
        if (mode == _state.value.mode && (_state.value.loading || _state.value.files.isNotEmpty())) return
        scanJob?.cancel()
        _state.value = UiState(mode = mode)
        scan()
    }

    /** Gọi từ màn Scan khi bấm "Quét ngay". */
    fun startScan(mode: ScanMode) {
        _state.value = UiState(mode = mode)
        scan()
    }

    fun cancelScan() {
        scanJob?.cancel()
        _state.update { it.copy(loading = false) }
    }

    /** Quét lại theo mode hiện tại (Result gọi sau khi khôi phục). */
    fun scan() {
        scanJob?.cancel()
        val mode = _state.value.mode
        _state.update { UiState(mode = it.mode, loading = true, filter = it.filter) }
        scanJob = viewModelScope.launch {
            repo.scan(mode)
                .onCompletion { cause ->
                    _state.update { s -> s.copy(loading = false) }
                    when {
                        cause == null -> {
                            Log.d("RecoveryScan", "DONE: ${_state.value.files.size} files")
                            _events.send(Event.ScanFinished)
                        }
                        cause is CancellationException -> Log.d("RecoveryScan", "CANCELLED")
                        else -> Log.e("RecoveryScan", "FAILED", cause)
                    }
                }
                .catch { _events.send(Event.Message("Lỗi quét: ${it.message}")) }
                .collect { batch ->
                    Log.d("RecoveryScan", "batch +${batch.size}")
                    _state.update { s ->
                        s.copy(
                            files = (s.files + batch)
                                .distinctBy { it.path ?: it.id }
                                .sortedByDescending { it.displayDate })
                    }
                }
        }
    }

    fun setFilter(source: Source?) = _state.update { it.copy(filter = source) }

    fun toggleSelect(id: String) = _state.update { s ->
        s.copy(selected = if (id in s.selected) s.selected - id else s.selected + id)
    }

    fun selectAllVisible() =
        _state.update { s -> s.copy(selected = s.visible.map { it.id }.toSet()) }

    fun clearSelection() = _state.update { it.copy(selected = emptySet()) }

    fun restoreSelected() {
        viewModelScope.launch {
            val s = _state.value
            val picked = s.files.filter { it.id in s.selected }
            if (picked.isEmpty()) return@launch

            val (trash, others) = picked.partition { it.source == Source.SYSTEM_TRASH }

            if (others.isNotEmpty()) {
                val ok = others.count { repo.restoreFile(it) }
                _events.send(Event.Message("Đã khôi phục $ok/${others.size} file vào thư mục Recovered"))
            }
            if (trash.isNotEmpty()) {
                repo.createTrashRestoreRequest(trash.mapNotNull { it.uri })
                    ?.let { _events.send(Event.LaunchTrashRequest(it)) }
                // Activity gọi vm.scan() trong result callback
            } else {
                clearSelection()
                scan()
            }
        }
    }

    /** Bật mirror ảnh/video mới để các lần xóa sau còn khôi phục được. */
    fun enableAutoBackup() {
        backup.enable()
        MediaSyncWorker.schedule(context)
    }
}