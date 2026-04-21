package com.smkn7smg.sijainventory.feature.loan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoanUIState(
    val loans: List<LoanItemUi> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class LoanViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(LoanUIState())
    val uiState: StateFlow<LoanUIState> = _uiState.asStateFlow()

    init {
        loadLoans()
    }

    fun loadLoans() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            kotlinx.coroutines.delay(500)
            _uiState.update {
                it.copy(
                    loans = sampleLoans,
                    isLoading = false
                )
            }
        }
    }

    fun extendLoan(loanId: String) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    loans = state.loans.map { loan ->
                        if (loan.id == loanId) {
                            loan.copy(
                                duration = "Extended to ${getExtendedDuration(loan.duration)}",
                                durationMinutes = loan.durationMinutes + 60
                            )
                        } else loan
                    }
                )
            }
        }
    }

    fun returnLoan(loanId: String) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    loans = state.loans.map { loan ->
                        if (loan.id == loanId) {
                            loan.copy(
                                status = LoanStatus.RETURNED,
                                returnDate = System.currentTimeMillis()
                            )
                        } else loan
                    }
                )
            }
        }
    }

    private fun getExtendedDuration(currentDuration: String): String {
        return when (currentDuration) {
            "45 Menit" -> "1 Jam 45 Menit"
            "1 Jam 30 Menit" -> "2 Jam 30 Menit"
            "2 Jam 15 Menit" -> "3 Jam 15 Menit"
            "3 Jam" -> "4 Jam"
            else -> currentDuration
        }
    }
}