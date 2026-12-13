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
package com.scrolless.app.core.data.repository

import com.scrolless.app.core.data.database.dao.UserSettingsDao
import com.scrolless.app.core.data.database.model.selectedContentTargetsOrDefault
import com.scrolless.app.core.data.database.model.selectedFullAppPackagesSet
import com.scrolless.app.core.model.BlockableApp
import com.scrolless.app.core.repository.BlockingTargetsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BlockingTargetsRepositoryImpl @Inject constructor(
    private val userSettingsDao: UserSettingsDao,
) : BlockingTargetsRepository {

    override fun observeSelectedContentTargets(): Flow<Set<BlockableApp>> =
        userSettingsDao.observeUserSettings().map { settings ->
            settings.selectedContentTargetsOrDefault()
        }

    override fun observeSelectedFullAppPackages(): Flow<Set<String>> =
        userSettingsDao.observeUserSettings().map { settings ->
            settings.selectedFullAppPackagesSet()
        }

    override suspend fun updateSelectedContentTargets(targets: Set<BlockableApp>) {
        val serialized = targets.map { it.name }.sorted().joinToString(",")
        userSettingsDao.setSelectedContentTargetsRaw(serializedTargets = serialized, configured = true)
    }

    override suspend fun updateSelectedFullAppPackages(packages: Set<String>) {
        val serialized = packages
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .sorted()
            .joinToString(",")
        userSettingsDao.setSelectedFullAppPackagesRaw(serialized)
    }
}