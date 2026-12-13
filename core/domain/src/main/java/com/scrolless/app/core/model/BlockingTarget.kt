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
package com.scrolless.app.core.model

import androidx.compose.runtime.Immutable

@Immutable
sealed interface BlockingTarget {
    val stableId: String

    @Immutable
    data class Content(val app: BlockableApp) : BlockingTarget {
        override val stableId: String = "content:${app.name}"
    }

    @Immutable
    data class FullApp(val packageName: String) : BlockingTarget {
        override val stableId: String = "full:$packageName"
    }

    companion object {
        fun parse(stableId: String): BlockingTarget? {
            if (stableId.startsWith("content:")) {
                val appName = stableId.removePrefix("content:")
                return BlockableApp.entries.find { it.name == appName }?.let(::Content)
            }
            if (stableId.startsWith("full:")) {
                val packageName = stableId.removePrefix("full:")
                if (packageName.isNotBlank()) return FullApp(packageName)
            }

            // Backward compatibility: old rows used enum names directly.
            return BlockableApp.entries.find { it.name == stableId }?.let(::Content)
        }

        fun fromContentAppName(appName: String): BlockingTarget? =
            BlockableApp.entries.find { it.name == appName }?.let(::Content)
    }
}