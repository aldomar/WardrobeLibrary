package com.wardrobelibrary.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wardrobelibrary.backup.BackupException
import com.wardrobelibrary.backup.BackupFormat
import com.wardrobelibrary.backup.ClosetBackup
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

data class SettingsUiState(
    /** "Last backup: 4 December 2026, 32 items" or "Last backup: never". */
    val lastBackup: String = "",
    /** "Version 0.2 (build 2)". */
    val version: String = "",
    /** What's happening now ("Saving photo 40 of 85"); null when nothing is. */
    val progress: String? = null,
    /** The result of the last save or restore, in words; stays until the next one. */
    val message: String? = null,
    /** A checked backup waiting for the user's Replace / Cancel. */
    val pending: ClosetBackup.Pending? = null,
) {
    val busy: Boolean get() = progress != null
}

class SettingsViewModel(private val backup: ClosetBackup) : ViewModel() {
    private val state = MutableStateFlow(SettingsUiState())
    val ui: StateFlow<SettingsUiState> = state.asStateFlow()

    init {
        val version = backup.appVersion()
        state.update { it.copy(version = "Version ${version.name} (build ${version.build})", lastBackup = lastBackupText()) }
    }

    /** The name suggested in Android's "Save to" screen. */
    fun suggestedFileName(): String = BackupFormat.suggestedFileName(LocalDate.now().toString())

    /** [uri] is null if the user backed out of the "Save to" screen. */
    fun save(uri: Uri?) {
        if (uri == null || state.value.busy) return
        start("Saving the backup")
        viewModelScope.launch {
            val message = try {
                val saved = backup.save(uri, ::progress)
                "Backup saved: ${BackupFormat.count(saved.itemCount, "item")}, " +
                    "${BackupFormat.count(saved.photoCount, "photo")}. Keep the file somewhere safe."
            } catch (e: Exception) {
                "The backup was not saved. ${problemText(e, "Try another folder, or check the phone has free space.")}"
            }
            state.update { it.copy(progress = null, message = message, lastBackup = lastBackupText()) }
        }
    }

    /** [uri] is null if the user backed out of the "Open" screen. */
    fun open(uri: Uri?) {
        if (uri == null || state.value.busy) return
        start("Reading the backup")
        viewModelScope.launch {
            try {
                val pending = backup.open(uri, ::progress)
                state.update { it.copy(progress = null, pending = pending) }
            } catch (e: Exception) {
                val message = "Nothing was restored. ${problemText(e, "The file couldn't be read. Try choosing it again.")}"
                state.update { it.copy(progress = null, message = message) }
            }
        }
    }

    /** The user said Replace. */
    fun confirmRestore() {
        val pending = state.value.pending ?: return
        state.update { it.copy(pending = null, progress = "Restoring", message = null) }
        viewModelScope.launch {
            val message = try {
                val count = backup.restore(pending, ::progress)
                "Closet restored: ${BackupFormat.count(count, "item")}."
            } catch (e: Exception) {
                "Nothing was restored, your closet is as it was. ${problemText(e, "Check the phone has free space.")}"
            }
            state.update { it.copy(progress = null, message = message) }
        }
    }

    /** The user said Cancel. */
    fun cancelRestore() {
        state.update { it.copy(pending = null, message = "Nothing was restored.") }
        backup.discardInBackground()
    }

    /** "Your closet has 12 items. This backup has 32 items and 85 photos, saved 4 Dec 2026, 18:30." */
    fun describe(pending: ClosetBackup.Pending): String {
        val info = pending.contents.info
        val saved = if (info.savedAt > 0) ", saved ${dateTime(info.savedAt)}" else ""
        return "Your closet has ${BackupFormat.count(pending.currentCount, "item")}. " +
            "This backup has ${BackupFormat.count(pending.contents.items.size, "item")} and " +
            "${BackupFormat.count(pending.contents.photos.size, "photo")}$saved."
    }

    override fun onCleared() {
        // A backup that was opened but neither restored nor cancelled: drop its unpacked copy.
        if (state.value.pending != null) backup.discardInBackground()
    }

    private fun start(text: String) = state.update { it.copy(progress = text, message = null) }

    private fun progress(text: String) = state.update { it.copy(progress = text) }

    private fun lastBackupText(): String {
        val saved = backup.lastSaved() ?: return "Last backup: never"
        return "Last backup: ${dateTime(saved.savedAt)}, ${BackupFormat.count(saved.itemCount, "item")}"
    }

    private fun problemText(e: Exception, otherwise: String): String =
        if (e is BackupException) e.message.orEmpty() else otherwise

    private fun dateTime(millis: Long): String =
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
            .format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))
}
