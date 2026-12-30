package com.healthmonitor.worker

import android.content.Context
import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class AutoBackupPreferencesTest {

    private lateinit var context: Context
    private lateinit var appContext: Context
    private lateinit var prefs: SharedPreferences

    @Before
    fun setUp() {
        appContext = mock()
        context = mock()
        prefs = mock()

        whenever(context.applicationContext).thenReturn(appContext)
        whenever(appContext.getSharedPreferences(any(), any())).thenReturn(prefs)

        val editor = mock<SharedPreferences.Editor>()
        whenever(prefs.edit()).thenReturn(editor)
        whenever(editor.putBoolean(any(), any())).thenReturn(editor)
        whenever(editor.putString(any(), any())).thenReturn(editor)
        whenever(editor.putLong(any(), any())).thenReturn(editor)
        whenever(editor.remove(any())).thenReturn(editor)
    }

    @Test
    fun isEnabled_defaultsToFalse() {
        whenever(prefs.getBoolean(any(), any())).thenReturn(false)
        assertFalse(AutoBackupPreferences.isEnabled(context))
    }

    @Test
    fun setEnabled_storesValue() {
        val editor = prefs.edit()
        AutoBackupPreferences.setEnabled(context, true)
        verify(editor).putBoolean("auto_backup_enabled", true)
    }

    @Test
    fun getFolderUri_defaultsToNull() {
        whenever(prefs.getString(any(), any())).thenReturn(null)
        assertNull(AutoBackupPreferences.getFolderUri(context))
    }

    @Test
    fun getFolderUri_returnsStoredValue() {
        whenever(prefs.getString("auto_backup_folder_uri", null)).thenReturn("content://tree/backup")
        assertEquals("content://tree/backup", AutoBackupPreferences.getFolderUri(context))
    }

    @Test
    fun getFolderUri_blankReturnsNull() {
        whenever(prefs.getString(any(), any())).thenReturn("")
        assertNull(AutoBackupPreferences.getFolderUri(context))
    }

    @Test
    fun setFolderUri_storesUri() {
        val editor = prefs.edit()
        AutoBackupPreferences.setFolderUri(context, "content://tree/backup")
        verify(editor).putString("auto_backup_folder_uri", "content://tree/backup")
    }

    @Test
    fun setFolderUri_nullStoresEmpty() {
        val editor = prefs.edit()
        AutoBackupPreferences.setFolderUri(context, null)
        verify(editor).putString("auto_backup_folder_uri", "")
    }

    @Test
    fun getLastBackupTimestamp_defaultsToZero() {
        whenever(prefs.getLong(any(), any())).thenReturn(0L)
        assertEquals(0L, AutoBackupPreferences.getLastBackupTimestamp(context))
    }

    @Test
    fun setLastBackupTimestamp_storesTimestamp() {
        val editor = prefs.edit()
        AutoBackupPreferences.setLastBackupTimestamp(context, 1234567890L)
        verify(editor).putLong("auto_backup_last_ms", 1234567890L)
    }

    @Test
    fun setEnabled_thenIsEnabled() {
        whenever(prefs.getBoolean(any(), any())).thenReturn(true)
        assertTrue(AutoBackupPreferences.isEnabled(context))
    }
}