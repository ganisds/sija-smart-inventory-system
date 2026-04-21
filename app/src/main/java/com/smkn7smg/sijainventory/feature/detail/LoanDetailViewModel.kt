package com.smkn7smg.sijainventory.feature.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoanDetailUiState(
    val detail: LoanDetailUi? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class LoanDetailViewModel @Inject constructor(
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoanDetailUiState())
    val uiState: StateFlow<LoanDetailUiState> = _uiState.asStateFlow()

    fun load(loanId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            kotlinx.coroutines.delay(400)

            val detail = sampleLoanDetails[loanId]
            if (detail != null) {
                _uiState.update { it.copy(isLoading = false, detail = detail) }
            } else {
                _uiState.update { it.copy(isLoading = false, error = "Detail peminjaman tidak ditemukan") }
            }
        }
    }
}