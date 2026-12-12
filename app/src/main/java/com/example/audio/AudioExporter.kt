package com.example.audio

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AudioExporter {
  suspend fun exportToDownloads(
    context: Context,
    sourcePath: String,
    title: String,
  ): Result<String> = withContext(Dispatchers.IO) {
    val sourceFile = File(sourcePath)
    if (!sourceFile.exists() || sourceFile.length() <= 44L) {
      return@withContext Result.failure(IllegalStateException("Audio file does not exist."))
    }

    val safeName = title
      .replace(Regex("[^a-zA-Z0-9_\\- ]"), "")
      .trim()
      .replace(" ", "_")
      .ifBlank { "ayan_ai_voice" }
      .take(40)
    val fileName = "${safeName}_${System.currentTimeMillis() % 10000}.wav"

    return@withContext try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val values = ContentValues().apply {
          put(MediaStore.Downloads.DISPLAY_NAME, fileName)
          put(MediaStore.Downloads.MIME_TYPE, "audio/wav")
          put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/AyanAI")
          put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
          ?: return@withContext Result.failure(IllegalStateException("Failed to create Downloads entry."))

        resolver.openOutputStream(uri)?.use { out ->
          sourceFile.inputStream().use { input -> input.copyTo(out) }
        } ?: return@withContext Result.failure(IllegalStateException("Unable to open output stream."))

        values.clear()
        values.put(MediaStore.Downloads.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        Result.success("Saved to Downloads/AyanAI/$fileName")
      } else {
        val exportDir = File(
          context.getExternalFilesDir(Environment.DIRECTORY_MUSIC),
          "AyanAI",
        ).apply { if (!exists()) mkdirs() }
        val destFile = File(exportDir, fileName)
        sourceFile.copyTo(destFile, overwrite = true)
        Result.success("Exported to ${destFile.absolutePath}")
      }
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  fun shareAudio(context: Context, sourcePath: String, title: String): Result<Unit> {
    val file = File(sourcePath)
    if (!file.exists()) {
      return Result.failure(IllegalStateException("Audio file not found."))
    }
    return try {
      val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file,
      )
      val intent = Intent(Intent.ACTION_SEND).apply {
        type = "audio/wav"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "Ayan AI Speech: $title")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
      val chooser = Intent.createChooser(intent, "Share Audio File").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(chooser)
      Result.success(Unit)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }
}
