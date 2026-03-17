package com.smkn7smg.sijainventory.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val userName: String = "User",
    val totalBorrowed: Int = 0,
    val pendingCount: Int = 0,
    val unreadNotifCount: Int = 0,
    val items: List<InventoryItemUi> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    // private val getInventoryUseCase: GetInventoryUseCase,
    // private val getUserProfileUseCase: GetUserProfileUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            kotlinx.coroutines.delay(600)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    userName = "Ganis Dwi",
                    totalBorrowed = 5,
                    pendingCount = 3,
                    unreadNotifCount = 4,
                    items = sampleItems
                )
            }
        }
    }

    fun refresh() = loadData()
}