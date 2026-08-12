package id.my.mowlandcodes.netscout

import android.content.Context
import id.my.mowlandcodes.netscout.util.ConsentManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers.anyInt
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mockito.`when`
import org.mockito.Mockito.mock

class ConsentManagerTest {

    private lateinit var fakePrefs: FakeSharedPreferences
    private lateinit var mockContext: Context
    private lateinit var consentManager: ConsentManager

    @Before
    fun setUp() {
        fakePrefs = FakeSharedPreferences()
        mockContext = mock(Context::class.java)
        `when`(mockContext.getSharedPreferences(anyString(), anyInt())).thenReturn(fakePrefs)
        consentManager = ConsentManager(mockContext)
    }

    @Test
    fun defaultConsentState_isFalse() {
        assertFalse(consentManager.hasAcceptedConsent)
    }

    @Test
    fun setConsentAccepted_updatesStateToTrue() {
        consentManager.hasAcceptedConsent = true
        assertTrue(consentManager.hasAcceptedConsent)
    }
}
