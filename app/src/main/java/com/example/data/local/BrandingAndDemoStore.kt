package com.example.data.local

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private val Context.kaizenDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "kaznu_kaizen_branding_prefs"
)

class BrandingAndDemoStore(private val context: Context) {

    private object Keys {
        val CUSTOM_LOGO_PATH = stringPreferencesKey("custom_logo_path")
        val REGISTERED_ACCOUNTS = stringPreferencesKey("registered_accounts_serialized")
    }

    val customLogoPathFlow: Flow<String?> = context.kaizenDataStore.data.map { prefs ->
        val path = prefs[Keys.CUSTOM_LOGO_PATH]
        if (!path.isNullOrBlank() && File(path).exists()) path else null
    }

    suspend fun saveCustomLogoFromUri(sourceUri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val logosDir = File(context.filesDir, "branding").apply { mkdirs() }
            val destFile = File(logosDir, "kaznu_logo_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext Result.failure(IllegalStateException("Не удалось прочитать выбранное изображение"))

            // Удаляем старые сохранённые файлы логотипов, оставляя новый
            logosDir.listFiles()?.forEach { file ->
                if (file.absolutePath != destFile.absolutePath) {
                    file.delete()
                }
            }

            context.kaizenDataStore.edit { prefs ->
                prefs[Keys.CUSTOM_LOGO_PATH] = destFile.absolutePath
            }
            Result.success(destFile.absolutePath)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resetCustomLogo() {
        withContext(Dispatchers.IO) {
            File(context.filesDir, "branding").deleteRecursively()
            context.kaizenDataStore.edit { prefs ->
                prefs.remove(Keys.CUSTOM_LOGO_PATH)
            }
        }
    }

    suspend fun copyPhotoToAppStorage(sourceUri: Uri, prefix: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val photosDir = File(context.filesDir, "photos").apply { mkdirs() }
                val destFile = File(photosDir, "${prefix}_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext Result.failure(IllegalStateException("Не удалось сохранить фото"))
                Result.success(Uri.fromFile(destFile).toString())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun createCameraCaptureFile(): File {
        val photosDir = File(context.filesDir, "photos").apply { mkdirs() }
        return File(photosDir, "cam_${System.currentTimeMillis()}.jpg")
    }
}
