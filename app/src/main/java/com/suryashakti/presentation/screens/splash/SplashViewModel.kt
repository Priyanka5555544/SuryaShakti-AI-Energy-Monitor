package com.suryashakti.presentation.screens.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suryashakti.util.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val prefs: PreferencesManager
) : ViewModel() {

    private val _destination = MutableStateFlow("")
    val destination: StateFlow<String> = _destination

    init {
        viewModelScope.launch {
            kotlinx.coroutines.delay(2500)
            val isFirst = prefs.isFirstLaunch.first()
            val isLoggedIn = prefs.isLoggedIn.first()
            _destination.value = when {
                isFirst -> "onboarding"
                isLoggedIn -> "home"
                else -> "login"
            }
            if (isFirst) prefs.setFirstLaunch(false)
        }
    }
}
