package com.scrolless.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scrolless.app.core.model.BlockableApp
import com.scrolless.app.core.repository.BlockingTargetsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@HiltViewModel
class ShortVideosSelectionViewModel @Inject constructor(
    private val blockingTargetsRepository: BlockingTargetsRepository,
) : ViewModel() {

    val uiState: StateFlow<ShortVideosSelectionUiState> =
        blockingTargetsRepository.observeSelectedContentTargets()
            .map { targets ->
                ShortVideosSelectionUiState(
                    selectedTargets = targets,
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ShortVideosSelectionUiState(),
            )

    private val selectionMutex = Mutex()

    fun onTargetSelectionChange(
        target: BlockableApp,
        selected: Boolean,
    ) {
        viewModelScope.launch {
            selectionMutex.withLock {
                val currentTargets = blockingTargetsRepository
                    .observeSelectedContentTargets()
                    .first()
                    .toMutableSet()

                if (selected) {
                    currentTargets.add(target)
                } else {
                    currentTargets.remove(target)
                }

                blockingTargetsRepository.updateSelectedContentTargets(
                    currentTargets,
                )
            }
        }
    }
}

data class ShortVideosSelectionUiState(
    val selectedTargets: Set<BlockableApp> = emptySet(),
)
