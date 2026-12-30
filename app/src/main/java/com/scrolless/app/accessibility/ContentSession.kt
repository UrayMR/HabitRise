/*
 * Copyright (C) 2026 Scrolless
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.scrolless.app.accessibility

import com.scrolless.app.core.model.ContentBlockAction
import com.scrolless.app.core.model.BlockingTarget
import com.scrolless.app.core.model.ResolvedBlockableApp
import com.scrolless.app.ui.overlay.ContentCover

/** Information about blocked content detected on screen. */
internal data class DetectedBlockedContent(
    val app: ResolvedBlockableApp,
    val blockingSuppressed: Boolean,
    val cover: ContentCover? = null,
) {
    /** The action required for this screen: cover its video when possible, otherwise use the app's normal action. */
    val blockAction: ContentBlockAction
        get() = if (cover != null) ContentBlockAction.CoverVideoRegion else app.getBlockAction()

    /** Layout changes keep the session; changing the app or blocking action starts a new one. */
    fun canContinueWith(next: DetectedBlockedContent): Boolean = app == next.app && blockAction == next.blockAction
}

/** Tracks a viewing session while the user is inside blocked content. */
internal class ContentSession(var content: DetectedBlockedContent, val startedAtMillis: Long) {
    val app: ResolvedBlockableApp get() = content.app

    /** Whether blocking is temporarily skipped for this screen while viewing time is still counted. */
    val blockingSuppressed: Boolean get() = content.blockingSuppressed

    /** Whether a cover has stopped this session's viewing time but screen detection must continue. */
    var isCovered: Boolean = false
        private set

    /** Prevents more than one usage record from being produced for this visit. */
    private var viewingFinished: Boolean = false

    /**
     * Marks the video as covered and returns the viewing period that just ended.
     * Later calls return `null` so the same viewing time cannot be saved twice.
     */
    fun cover(nowMillis: Long): FinishedViewing? {
        if (viewingFinished) return null
        isCovered = true
        return finishOnce(nowMillis)
    }

    /**
     * Ends this visit and returns its viewing period.
     * Later calls return `null` because a visit must be saved only once.
     */
    fun finish(nowMillis: Long): FinishedViewing? {
        if (viewingFinished) return null
        return finishOnce(nowMillis)
    }

    private fun finishOnce(nowMillis: Long): FinishedViewing {
        viewingFinished = true
        return FinishedViewing(app, startedAtMillis, maxOf(startedAtMillis, nowMillis))
    }
}

/** Completed viewing session ready to be saved to usage history. */
internal data class FinishedViewing(val app: ResolvedBlockableApp, val startedAtMillis: Long, val endedAtMillis: Long) {
    val durationMillis: Long get() = endedAtMillis - startedAtMillis
}

/** Tracks a full-app visit and its currently active usage period. */
internal class FullAppSession(
    val packageName: String,
    val startedAtMillis: Long,
) {
    val target: BlockingTarget.FullApp = BlockingTarget.FullApp(packageName)

    private var finished = false
    private var activePeriodStartMillis: Long? = startedAtMillis

    /** Start time of the current active period, or null while blocking is displayed. */
    val activePeriodStartedAtMillis: Long?
        get() = activePeriodStartMillis

    val isActive: Boolean
        get() = activePeriodStartMillis != null

    /**
     * Ends the current active period without finishing the overall app visit.
     * Returns null when the session is already paused or finished.
     */
    fun pause(nowMillis: Long): FinishedFullAppViewing? {
        if (finished) return null
        return finishActivePeriod(nowMillis)
    }

    /**
     * Starts a new active period after the blocking overlay is removed.
     * Returns false when already active or when the visit has finished.
     */
    fun resume(nowMillis: Long): Boolean {
        if (finished || isActive) return false

        activePeriodStartMillis = nowMillis
        return true
    }

    /** Finishes the overall visit and returns its last active period, if any. */
    fun finish(nowMillis: Long): FinishedFullAppViewing? {
        if (finished) return null

        val finishedPeriod = finishActivePeriod(nowMillis)
        finished = true
        return finishedPeriod
    }

    private fun finishActivePeriod(nowMillis: Long): FinishedFullAppViewing? {
        val periodStart = activePeriodStartMillis ?: return null
        activePeriodStartMillis = null

        return FinishedFullAppViewing(
            packageName = packageName,
            startedAtMillis = periodStart,
            endedAtMillis = maxOf(periodStart, nowMillis),
        )
    }
}

/** A completed active usage period ready to be saved. */
internal data class FinishedFullAppViewing(
    val packageName: String,
    val startedAtMillis: Long,
    val endedAtMillis: Long,
) {
    val durationMillis: Long
        get() = endedAtMillis - startedAtMillis

    val target: BlockingTarget.FullApp
        get() = BlockingTarget.FullApp(packageName)
}

