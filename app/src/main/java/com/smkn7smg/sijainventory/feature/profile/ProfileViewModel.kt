package com.smkn7smg.sijainventory.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val name: String = "Ganis Dwi Setiawan",
    val nisOrEmail: String = "1234567890",
    val role: String = "Siswa · XIII SIJA 2",
    val avatarUrl: String? = null,
    val activeLoanCount: Int = 2,
    val totalLoanCount: Int = 14,
    val pendingCount: Int = 1
) {
    val initials: String get() = name
        .split(" ")
        .take(2)
        .joinToString("") { it.firstOrNull()?.uppercase() ?: "" }
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    // private val getUserProfileUseCase: GetUserProfileUseCase,
    // private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            // logoutUseCase()
            onDone()
        }
    }
}