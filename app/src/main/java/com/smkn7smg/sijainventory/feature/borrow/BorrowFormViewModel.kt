package com.smkn7smg.sijainventory.feature.borrow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.smkn7smg.sijainventory.feature.home.InventoryItemUi
import com.smkn7smg.sijainventory.feature.home.sampleItems
import javax.inject.Inject

data class BorrowFormUiState(
    val item: InventoryItemUi? = null,
    val fullName: String = "",
    val fullNameError: String? = null,
    val selectedKelas: String = "",
    val kelasExpanded: Boolean = false,
    val kelasError: String? = null,
    val loanType: LoanType = LoanType.IMMEDIATE,
    val selectedDuration: String = "45 Menit",
    val customDuration: String = "",
    val quantity: Int = 1,
    val quantityError: String? = null,
    val selectedReason: String = "",
    val customReason: String = "",
    val scheduledDate: Long? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class BorrowFormViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(BorrowFormUiState())
    val uiState: StateFlow<BorrowFormUiState> = _uiState.asStateFlow()

    val kelasOptions = listOf(
        "X SIJA 1", "X SIJA 2",
        "XI SIJA 1", "XI SIJA 2",
        "XII SIJA 1", "XII SIJA 2"
    )

    val durationOptions = listOf("45 Menit", "1 Jam 30 Menit", "2 Jam 15 Menit", "3 Jam", "Lainnya")
    val reasonOptions = listOf("Untuk praktik", "Butuh untuk presentasi", "Ingin buat tugas jurusan", "Lainnya")

    fun loadItem(itemId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            // TODO: Replace with actual repository call
            kotlinx.coroutines.delay(300)
            val item = sampleItems.find { it.id == itemId }
            _uiState.update {
                it.copy(
                    item = item,
                    isLoading = false,
                    quantity = 1
                )
            }
        }
    }

    fun updateFullName(name: String) {
        _uiState.update {
            it.copy(
                fullName = name,
                fullNameError = if (name.isBlank()) "Nama lengkap harus diisi" else null
            )
        }
    }

    fun toggleKelasExpanded(expanded: Boolean? = null) {
        _uiState.update {
            it.copy(kelasExpanded = expanded ?: !it.kelasExpanded)
        }
    }

    fun updateKelas(kelas: String) {
        _uiState.update {
            it.copy(
                selectedKelas = kelas,
                kelasError = null
            )
        }
    }

    fun updateLoanType(type: LoanType) {
        _uiState.update { it.copy(loanType = type) }
    }

    fun updateDuration(duration: String) {
        _uiState.update { it.copy(selectedDuration = duration) }
    }

    fun updateCustomDuration(duration: String) {
        _uiState.update { it.copy(customDuration = duration) }
    }

    fun increaseQuantity() {
        _uiState.value.item?.let { item ->
            if (_uiState.value.quantity < item.stock) {
                _uiState.update {
                    it.copy(
                        quantity = it.quantity + 1,
                        quantityError = null
                    )
                }
            } else {
                _uiState.update {
                    it.copy(quantityError = "Jumlah melebihi stok yang tersedia")
                }
            }
        }
    }

    fun decreaseQuantity() {
        if (_uiState.value.quantity > 1) {
            _uiState.update {
                it.copy(
                    quantity = it.quantity - 1,
                    quantityError = null
                )
            }
        }
    }

    fun updateReason(reason: String) {
        _uiState.update { it.copy(selectedReason = reason) }
    }

    fun updateCustomReason(reason: String) {
        _uiState.update { it.copy(customReason = reason) }
    }

    fun updateScheduledDate(date: Long) {
        _uiState.update { it.copy(scheduledDate = date) }
    }

    fun submitLoan(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val currentState = _uiState.value
            var hasError = false

            if (currentState.fullName.isBlank()) {
                _uiState.update { it.copy(fullNameError = "Nama lengkap harus diisi") }
                hasError = true
            }

            if (currentState.selectedKelas.isBlank()) {
                _uiState.update { it.copy(kelasError = "Kelas harus dipilih") }
                hasError = true
            }

            if (currentState.quantity > (currentState.item?.stock ?: 0)) {
                _uiState.update {
                    it.copy(quantityError = "Jumlah melebihi stok yang tersedia")
                }
                hasError = true
            }

            val finalDuration = if (currentState.selectedDuration == "Lainnya") {
                currentState.customDuration
            } else {
                currentState.selectedDuration
            }

            if (finalDuration.isBlank()) {
                hasError = true
            }

            val finalReason = if (currentState.selectedReason == "Lainnya") {
                currentState.customReason
            } else {
                currentState.selectedReason
            }

            if (finalReason.isBlank()) {
                hasError = true
            }

            if (hasError) return@launch

            _uiState.update { it.copy(isSubmitting = true) }

            // TODO: Replace with actual API call
            kotlinx.coroutines.delay(1500)

            _uiState.update { it.copy(isSubmitting = false) }
            onSuccess()
        }
    }
}