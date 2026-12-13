package com.maxrave.simpmusic.ui.profile

import kotlin.test.Test
import kotlin.test.assertEquals

class ProfileItemsTest {
    @Test
    fun initialsUseTheFirstLetterOfTheFirstAndLastWord() {
        assertEquals("SO", initialsOf("Stanley Okoye"))
        assertEquals("S", initialsOf("Stanley"))
        assertEquals("AC", initialsOf("A B C"))
        assertEquals("SO", initialsOf("  stanley   okoye  "))
    }

    @Test
    fun aMissingNameHasNoInitials() {
        assertEquals("", initialsOf(null))
        assertEquals("", initialsOf("   "))
    }

    @Test
    fun theDisplayNameFallsBackToTheSignInState() {
        assertEquals("Stanley", ProfileUi(name = " Stanley ", signedIn = true).displayName)
        assertEquals("Listener", ProfileUi(name = " ", signedIn = true).displayName)
        assertEquals("Guest", ProfileUi(name = null, signedIn = false).displayName)
    }

    @Test
    fun mixFollowsSignInAndAnalyticsFollowsLocalTracking() {
        assertEquals(false, ProfileUi(name = null, signedIn = false).showMixForYou)
        assertEquals(true, ProfileUi(name = null, signedIn = true).showMixForYou)
        assertEquals(false, ProfileUi(name = null, signedIn = true).showAnalytics)
        assertEquals(true, ProfileUi(name = null, signedIn = true, localTrackingEnabled = true).showAnalytics)
        assertEquals(true, ProfileUi(name = null, signedIn = false, localTrackingEnabled = true).showAnalytics)
    }

    @Test
    fun aGuestIsNotSignedIn() {
        val guest = ProfileUi(name = null, signedIn = false)
        assertEquals(false, guest.signedIn)
        val listener = ProfileUi(name = null, signedIn = true)
        assertEquals(true, listener.signedIn)
    }
}
