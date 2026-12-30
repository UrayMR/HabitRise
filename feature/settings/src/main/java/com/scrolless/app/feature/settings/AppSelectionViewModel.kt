
package com.scrolless.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scrolless.app.core.repository.BlockingTargetsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class AppSelectionViewModel @Inject constructor(
    private val installedAppsProvider: InstalledAppsProvider,
    private val blockingTargetsRepository: BlockingTargetsRepository,
) : ViewModel() {

    private val installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    private val isLoading = MutableStateFlow(true)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AppSelectionUiState> = combine(
        installedApps,
        blockingTargetsRepository.observeSelectedFullAppPackages(),
        isLoading,
        errorMessage,
    ) { apps, selectedPackages, loading, error ->
        AppSelectionUiState(
            apps = apps,
            selectedPackages = selectedPackages,
            isLoading = loading,
            errorMessage = error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppSelectionUiState(),
    )

    init {
        loadInstalledApps()
    }

    private fun loadInstalledApps() {
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null

            try {
                val apps = withContext(Dispatchers.IO) {
                    installedAppsProvider.getInstalledApps()
                }

                installedApps.value = apps
            } catch (exception: Exception) {
                errorMessage.value = exception.message
                    ?: "Failed to load installed applications."
            } finally {
                isLoading.value = false
            }
        }
    }

    fun onAppSelectionChange(packageName: String, selected: Boolean) {
        viewModelScope.launch {
            // val currentSelection =
            //     blockingTargetsRepository.observeSelectedFullAppPackages()

            // The repository is the single source of truth.
            val currentPackages = uiState.value.selectedPackages.toMutableSet()

            if (selected) {
                currentPackages.add(packageName)
            } else {
                currentPackages.remove(packageName)
            }

            blockingTargetsRepository.updateSelectedFullAppPackages(
                currentPackages,
            )
        }
    }

    fun refreshInstalledApps() {
        loadInstalledApps()
    }
}

data class AppSelectionUiState(
    val apps: List<InstalledAppInfo> = emptyList(),
    val selectedPackages: Set<String> = emptySet(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)
