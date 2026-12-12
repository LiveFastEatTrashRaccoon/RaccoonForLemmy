package com.livefast.eattrash.raccoonforlemmy.core.utils.fs

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import okio.FileSystem
import okio.Path
import java.io.InputStreamReader
import java.io.OutputStreamWriter

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultFileSystemManager(
    private val context: Context,
) : FileSystemManager {
    override val isSupported = true

    @Composable
    override fun readFromFile(
        mimeTypes: Array<String>,
        callback: (String?) -> Unit,
    ) {
        val launcher =
            rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                if (uri != null) {
                    val stream = context.contentResolver.openInputStream(uri)
                    InputStreamReader(stream).use { reader ->
                        val content = reader.readText()
                        callback(content)
                    }
                }
            }
        SideEffect {
            launcher.launch(mimeTypes)
        }
    }

    @Composable
    override fun writeToFile(
        mimeType: String,
        name: String,
        data: String,
        callback: (Boolean) -> Unit,
    ) {
        val launcher =
            rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(mimeType)) { uri ->
                if (uri != null) {
                    val stream = context.contentResolver.openOutputStream(uri)
                    OutputStreamWriter(stream).use { writer ->
                        writer.write(data)
                        callback(true)
                    }
                }
            }
        SideEffect {
            launcher.launch(name)
        }
    }

    override fun getTempDir(): Path = FileSystem.SYSTEM_TEMPORARY_DIRECTORY
}
