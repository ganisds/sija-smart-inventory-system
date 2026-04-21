package com.smkn7smg.sijainventory.feature.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ItemDetailUiState(
    val detail: InventoryItemDetail? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ItemDetailViewModel @Inject constructor(
    // private val getInventoryDetailUseCase: GetInventoryDetailUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ItemDetailUiState())
    val uiState: StateFlow<ItemDetailUiState> = _uiState.asStateFlow()

    fun load(itemId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            kotlinx.coroutines.delay(400)

            // TODO: ganti dengan → getInventoryDetailUseCase(itemId).collect { resource -> ... }
            val detail = sampleItemDetails[itemId]
            if (detail != null) {
                _uiState.update { it.copy(isLoading = false, detail = detail) }
            } else {
                _uiState.update { it.copy(isLoading = false, error = "Barang tidak ditemukan") }
            }
        }
    }
}