package com.scrolless.app.accessibility

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FullAppSessionTest {

    @Test
    fun `pausing ends active period only once`() {
        val session = FullAppSession("com.example.app", 1_000L)

        val finished = session.pause(5_000L)

        assertEquals(4_000L, finished?.durationMillis)
        assertFalse(session.isActive)
        assertNull(session.pause(10_000L))
    }

    @Test
    fun `resuming starts a new active period without counting blocked time`() {
        val session = FullAppSession("com.example.app", 1_000L)

        assertEquals(4_000L, session.pause(5_000L)?.durationMillis)
        assertTrue(session.resume(20_000L))

        val finished = session.finish(25_000L)

        assertEquals(5_000L, finished?.durationMillis)
        assertEquals(20_000L, finished?.startedAtMillis)
        assertFalse(session.isActive)
    }

    @Test
    fun `cannot resume an already active session`() {
        val session = FullAppSession("com.example.app", 1_000L)

        assertFalse(session.resume(5_000L))
        assertEquals(1_000L, session.activePeriodStartedAtMillis)
    }

    @Test
    fun `finishing while paused produces no additional usage`() {
        val session = FullAppSession("com.example.app", 1_000L)

        session.pause(5_000L)

        assertNull(session.finish(20_000L))
        assertFalse(session.resume(25_000L))
    }

    @Test
    fun `finishing an active session can only happen once`() {
        val session = FullAppSession("com.example.app", 1_000L)

        assertEquals(4_000L, session.finish(5_000L)?.durationMillis)
        assertNull(session.finish(10_000L))
    }

    @Test
    fun `clock moving backwards cannot record negative usage`() {
        val session = FullAppSession("com.example.app", 10_000L)

        assertEquals(0L, session.finish(1_000L)?.durationMillis)
    }
}
