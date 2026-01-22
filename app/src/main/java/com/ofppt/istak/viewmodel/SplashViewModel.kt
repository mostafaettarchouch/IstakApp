package com.ofppt.istak.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ofppt.istak.data.local.TokenManager
import com.ofppt.istak.data.local.UserDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val tokenManager: TokenManager,
    private val userDao: UserDao
) : ViewModel() {

    private val _startDestination = MutableStateFlow<String?>(null)
    val startDestination: StateFlow<String?> = _startDestination

    init {
        checkLoginState()
    }

    private fun checkLoginState() {
        viewModelScope.launch {
            val token = tokenManager.token.firstOrNull()
            val user = userDao.getUser().firstOrNull()

            if (!token.isNullOrEmpty() && user != null) {
                if (user.role == "stagiaire") {
                    _startDestination.value = "stagiaire_dashboard"
                } else if (user.role == "formateur") {
                    _startDestination.value = "formateur_dashboard"
                } else {
                    _startDestination.value = "login"
                }
            } else {
                _startDestination.value = "login"
            }
        }
    }
}
