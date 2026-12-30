package com.buildfleet.presentation.profile

import androidx.lifecycle.ViewModel
import com.buildfleet.data.model.UserProfile
import com.buildfleet.data.model.UserRole
import com.buildfleet.data.remote.RemoteDataSource
import com.buildfleet.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    remoteDataSource: RemoteDataSource
) : ViewModel() {

    val user: StateFlow<UserProfile?> = authRepository.currentUser
    val backendModeLabel: String = remoteDataSource.backendModeLabel

    fun switchWorkspace(targetRole: UserRole) {
        authRepository.switchRole(targetRole)
    }

    fun updateProfile(fullName: String, email: String, phone: String, companyName: String) {
        authRepository.updateProfile(fullName, email, phone, companyName)
    }

    fun toggleNotifications(enabled: Boolean) {
        authRepository.toggleNotifications(enabled)
    }

    fun addSavedLocation(location: String) {
        authRepository.addSavedLocation(location)
    }

    fun logout() {
        authRepository.logout()
    }
}
