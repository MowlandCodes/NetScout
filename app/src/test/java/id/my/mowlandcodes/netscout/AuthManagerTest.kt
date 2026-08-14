package id.my.mowlandcodes.netscout

import id.my.mowlandcodes.netscout.util.AuthManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock

class AuthManagerTest {

    private lateinit var fakePrefs: FakeSharedPreferences
    private lateinit var authManager: AuthManager

    @Before
    fun setUp() {
        fakePrefs = FakeSharedPreferences()
        authManager = AuthManager(mock(), customPrefs = fakePrefs)
    }

    @Test
    fun setPin_savesPinAndEnablesSecurity() {
        assertFalse(authManager.isPinSet())
        assertFalse(authManager.isSecurityPinEnabled)

        val result = authManager.setPin("1234")
        assertTrue(result)
        assertTrue(authManager.isPinSet())
        assertTrue(authManager.isSecurityPinEnabled)
    }

    @Test
    fun setPin_rejectsShortPin() {
        val result = authManager.setPin("12")
        assertFalse(result)
        assertFalse(authManager.isPinSet())
    }

    @Test
    fun verifyPin_returnsTrueForCorrectPin() {
        authManager.setPin("123456")

        assertTrue(authManager.verifyPin("123456"))
        assertFalse(authManager.verifyPin("000000"))
    }

    @Test
    fun clearPin_removesPinAndDisablesSecurity() {
        authManager.setPin("1234")
        assertTrue(authManager.isPinSet())

        authManager.clearPin()
        assertFalse(authManager.isPinSet())
        assertFalse(authManager.isSecurityPinEnabled)
    }
}
