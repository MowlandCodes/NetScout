package id.my.mowlandcodes.netscout

import android.content.Context
import id.my.mowlandcodes.netscout.util.SettingsManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock

class SettingsManagerTest {

    private lateinit var fakePrefs: FakeSharedPreferences
    private lateinit var mockContext: Context
    private lateinit var settingsManager: SettingsManager

    @Before
    fun setUp() {
        fakePrefs = FakeSharedPreferences()
        mockContext = mock(Context::class.java)
        settingsManager = SettingsManager(mockContext, fakePrefs)
    }

    @Test
    fun defaultApiKey_isNull() {
        assertNull(settingsManager.nvdApiKey)
    }

    @Test
    fun setApiKey_storesValueCorrectly() {
        settingsManager.nvdApiKey = "test-api-key-12345"
        assertEquals("test-api-key-12345", settingsManager.nvdApiKey)
    }

    @Test
    fun setEmptyApiKey_removesValue() {
        settingsManager.nvdApiKey = "test-api-key-12345"
        settingsManager.nvdApiKey = ""
        assertNull(settingsManager.nvdApiKey)
    }
}
