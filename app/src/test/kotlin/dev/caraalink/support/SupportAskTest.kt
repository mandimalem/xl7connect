package dev.caraalink.support

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SupportAskTest {
    private val day = 24L * 60 * 60 * 1000
    private val now = 1_000 * day

    /**
     * The upstream donation ask (Ali Morgan) is disabled in this build, so isDue()
     * never returns true regardless of helped/supported state, elapsed time, a clock
     * moved backwards, or the weekly car-page interval.
     */
    @Test
    fun donationAskIsDisabled() {
        assertFalse(SupportAsk.isDue(helped = true, supported = false, lastShownAt = 0, now = now))
        assertFalse(SupportAsk.isDue(helped = true, supported = false, lastShownAt = now - 30 * day, now = now))
        assertFalse(SupportAsk.isDue(helped = true, supported = false, lastShownAt = now + 5 * day, now = now))
        assertFalse(
            SupportAsk.isDue(
                helped = true, supported = false, lastShownAt = now - 7 * day, now = now,
                interval = SupportAsk.CAR_PAGE_INTERVAL_MS,
            ),
        )
    }

    @Test
    fun egyptComesFromTheSimThenTheNetworkThenTheTimeZone() {
        assertTrue(SupportAsk.inEgypt(simCountry = "EG", networkCountry = "sa", timeZoneId = "Asia/Riyadh"))
        assertFalse(SupportAsk.inEgypt(simCountry = "ae", networkCountry = "eg", timeZoneId = "Africa/Cairo"))
        assertTrue(SupportAsk.inEgypt(simCountry = "", networkCountry = "eg", timeZoneId = "Europe/Paris"))
        assertTrue(SupportAsk.inEgypt(simCountry = null, networkCountry = null, timeZoneId = "Africa/Cairo"))
        assertFalse(SupportAsk.inEgypt(simCountry = null, networkCountry = "", timeZoneId = "Africa/Tunis"))
    }
}
