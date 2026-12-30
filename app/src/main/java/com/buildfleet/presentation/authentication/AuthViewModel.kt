package com.buildfleet.presentation.authentication

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import com.buildfleet.data.model.UserProfile
import com.buildfleet.data.model.UserRole
import com.buildfleet.data.repository.AuthRepository
import com.buildfleet.domain.model.Validators
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@Immutable
data class AuthUiState(
    val selectedRole: UserRole = UserRole.CUSTOMER,
    val loginIdentifier: String = "",
    val loginPassword: String = "",
    val otpMode: Boolean = false,
    val otpCode: String = "",
    val otpSent: Boolean = false,
    val fullName: String = "",
    val regEmail: String = "",
    val regPhone: String = "",
    val regPassword: String = "",
    val acceptedTerms: Boolean = false,
    val identifierError: String? = null,
    val passwordError: String? = null,
    val nameError: String? = null,
    val emailError: String? = null,
    val phoneError: String? = null,
    val termsError: String? = null,
    val infoMessage: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    val currentUser: StateFlow<UserProfile?> = authRepository.currentUser

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun selectRole(role: UserRole) {
        _uiState.update { it.copy(selectedRole = role) }
    }

    fun updateLoginIdentifier(value: String) = _uiState.update { it.copy(loginIdentifier = value, identifierError = null, infoMessage = null) }
    fun updateLoginPassword(value: String) = _uiState.update { it.copy(loginPassword = value, passwordError = null) }
    fun updateOtpCode(value: String) = _uiState.update { it.copy(otpCode = value.filter { ch -> ch.isDigit() }.take(6), infoMessage = null) }
    fun toggleOtpMode() = _uiState.update { it.copy(otpMode = !it.otpMode, otpSent = false, passwordError = null, infoMessage = null) }

    fun sendDemoOtp() {
        val state = _uiState.value
        val phoneErr = Validators.validateLoginIdentifier(state.loginIdentifier)
        if (phoneErr != null) {
            _uiState.update { it.copy(identifierError = phoneErr) }
            return
        }
        _uiState.update { it.copy(otpSent = true, otpCode = "482910", infoMessage = "Demo OTP sent: 482910 (auto-filled for testing)") }
    }

    fun triggerForgotPassword() {
        _uiState.update { it.copy(infoMessage = "Demo mode: Password reset link simulation triggered. Use any 6+ char password or Demo Entry.") }
    }

    fun login(): UserRole? {
        val state = _uiState.value
        val idErr = Validators.validateLoginIdentifier(state.loginIdentifier)
        val pwErr = if (state.otpMode) {
            if (state.otpCode.length < 4) "Enter the 6-digit demo OTP" else null
        } else {
            Validators.validatePassword(state.loginPassword)
        }
        if (idErr != null || pwErr != null) {
            _uiState.update { it.copy(identifierError = idErr, passwordError = pwErr) }
            return null
        }
        authRepository.loginWithCredentials(state.loginIdentifier, state.selectedRole)
        return state.selectedRole
    }

    fun updateFullName(value: String) = _uiState.update { it.copy(fullName = value, nameError = null) }
    fun updateRegEmail(value: String) = _uiState.update { it.copy(regEmail = value, emailError = null) }
    fun updateRegPhone(value: String) = _uiState.update { it.copy(regPhone = value, phoneError = null) }
    fun updateRegPassword(value: String) = _uiState.update { it.copy(regPassword = value, passwordError = null) }
    fun toggleTerms(accepted: Boolean) = _uiState.update { it.copy(acceptedTerms = accepted, termsError = null) }

    fun register(): UserRole? {
        val s = _uiState.value
        val nameErr = Validators.validateFullName(s.fullName)
        val emailErr = Validators.validateEmail(s.regEmail)
        val phoneErr = Validators.validateIndianPhone(s.regPhone)
        val pwErr = Validators.validatePassword(s.regPassword)
        val termsErr = if (!s.acceptedTerms) "Please accept the terms & conditions" else null

        if (listOf(nameErr, emailErr, phoneErr, pwErr, termsErr).any { it != null }) {
            _uiState.update {
                it.copy(
                    nameError = nameErr,
                    emailError = emailErr,
                    phoneError = phoneErr,
                    passwordError = pwErr,
                    termsError = termsErr
                )
            }
            return null
        }
        authRepository.registerUser(s.fullName, s.regEmail, s.regPhone, s.selectedRole)
        return s.selectedRole
    }

    fun loginDemoCustomer() {
        _uiState.update { it.copy(selectedRole = UserRole.CUSTOMER) }
        authRepository.loginAsDemoCustomer()
    }

    fun loginDemoOwner() {
        _uiState.update { it.copy(selectedRole = UserRole.OWNER) }
        authRepository.loginAsDemoOwner()
    }
}
