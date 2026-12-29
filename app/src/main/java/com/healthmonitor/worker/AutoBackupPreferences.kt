package com.healthmonitor.worker

import android.content.Context

object AutoBackupPreferences {
    private const val PREFS_NAME = "auto_backup_prefs"
    private const val KEY_ENABLED = "auto_backup_enabled"
    private const val KEY_FOLDER_URI = "auto_backup_folder_uri"
    private const val KEY_LAST_BACKUP_MS = "auto_backup_last_ms"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ENABLED, false)

    fun setEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun getFolderUri(context: Context): String? =
        prefs(context).getString(KEY_FOLDER_URI, null)?.takeIf { it.isNotBlank() }

    fun setFolderUri(context: Context, uriString: String?) {
        prefs(context).edit().putString(KEY_FOLDER_URI, uriString ?: "").apply()
    }

    fun getLastBackupTimestamp(context: Context): Long =
        prefs(context).getLong(KEY_LAST_BACKUP_MS, 0L)

    fun setLastBackupTimestamp(context: Context, timestampMs: Long) {
        prefs(context).edit().putLong(KEY_LAST_BACKUP_MS, timestampMs).apply()
    }
}
