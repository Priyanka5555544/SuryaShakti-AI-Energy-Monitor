package com.suryashakti.presentation.screens.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suryashakti.data.local.entity.NotificationEntity
import com.suryashakti.data.repository.NotificationRepository
import com.suryashakti.util.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotificationsUiState(val notifications: List<NotificationEntity> = emptyList())

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val prefs: PreferencesManager
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<NotificationsUiState> = prefs.userEmail.flatMapLatest { email ->
        if (email.isEmpty()) {
            flowOf(NotificationsUiState())
        } else {
            notificationRepository.getAllNotifications(email)
                .map { NotificationsUiState(notifications = it) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NotificationsUiState())

    fun markAsRead(id: Int) {
        viewModelScope.launch { notificationRepository.markAsRead(id) }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            val email = prefs.userEmail.first()
            if (email.isNotEmpty()) {
                notificationRepository.markAllAsRead(email)
            }
        }
    }
}
