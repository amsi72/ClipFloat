package com.clipfloat

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed interface TxtFileBridgeEvent {
    data class Opened(val uri: Uri) : TxtFileBridgeEvent
    data class Created(val uri: Uri) : TxtFileBridgeEvent
    data object Cancelled : TxtFileBridgeEvent
}

object TxtFileBridge {
    private val _events = MutableSharedFlow<TxtFileBridgeEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<TxtFileBridgeEvent> = _events.asSharedFlow()

    internal fun emit(event: TxtFileBridgeEvent) {
        _events.tryEmit(event)
    }
}

class TxtFileBridgeActivity : ComponentActivity() {

    private var resultEmitted = false

    private val openDocLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
            emitOnce(TxtFileBridgeEvent.Opened(uri))
        } else {
            emitOnce(TxtFileBridgeEvent.Cancelled)
        }
        finishSilently()
    }

    private val createDocLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            runCatching {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
            emitOnce(TxtFileBridgeEvent.Created(uri))
        } else {
            emitOnce(TxtFileBridgeEvent.Cancelled)
        }
        finishSilently()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        when (intent?.action) {
            ACTION_OPEN_TXT -> {
                runCatching {
                    openDocLauncher.launch(arrayOf("text/plain", "text/*"))
                }.onFailure {
                    emitOnce(TxtFileBridgeEvent.Cancelled)
                    finishSilently()
                }
            }

            ACTION_CREATE_TXT -> {
                val suggestedName = intent?.getStringExtra(EXTRA_SUGGESTED_NAME)
                    ?.takeIf { it.isNotBlank() }
                    ?: "nota.txt"
                runCatching {
                    createDocLauncher.launch(TxtFileRepository.normalizeFileName(suggestedName))
                }.onFailure {
                    emitOnce(TxtFileBridgeEvent.Cancelled)
                    finishSilently()
                }
            }

            else -> {
                emitOnce(TxtFileBridgeEvent.Cancelled)
                finishSilently()
            }
        }
    }

    override fun onDestroy() {
        if (!resultEmitted) {
            emitOnce(TxtFileBridgeEvent.Cancelled)
        }
        super.onDestroy()
    }

    private fun emitOnce(event: TxtFileBridgeEvent) {
        if (resultEmitted) return
        resultEmitted = true
        TxtFileBridge.emit(event)
    }

    private fun finishSilently() {
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
    }

    companion object {
        const val ACTION_OPEN_TXT = "com.clipfloat.action.OPEN_TXT"
        const val ACTION_CREATE_TXT = "com.clipfloat.action.CREATE_TXT"
        const val EXTRA_SUGGESTED_NAME = "com.clipfloat.extra.SUGGESTED_NAME"
    }
}
