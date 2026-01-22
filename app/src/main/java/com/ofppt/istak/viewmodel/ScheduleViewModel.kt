package com.ofppt.istak.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ofppt.istak.data.model.ScheduleData
import com.ofppt.istak.data.repository.StagiaireRepository
import com.ofppt.istak.data.local.UserDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScheduleViewModel @Inject constructor(
    private val repository: StagiaireRepository,
    private val userDao: UserDao
) : ViewModel() {

    private val _uiState = MutableStateFlow<ScheduleUiState>(ScheduleUiState.Loading)
    val uiState: StateFlow<ScheduleUiState> = _uiState

    init {
        fetchSchedule()
    }

    fun fetchSchedule(week: String? = null) {
        viewModelScope.launch {
            _uiState.value = ScheduleUiState.Loading
            try {
                val response = repository.getSchedule(week)
                if (response.isSuccessful && response.body()?.success == true) {
                    _uiState.value = ScheduleUiState.Success(response.body()!!.data)
                } else {
                    _uiState.value = ScheduleUiState.Error("Erreur: ${response.code()}")
                }
            } catch (e: Exception) {
                _uiState.value = ScheduleUiState.Error("Erreur réseau: ${e.message}")
            }
        }
    }
}

sealed class ScheduleUiState {
    object Loading : ScheduleUiState()
    data class Success(val data: ScheduleData) : ScheduleUiState()
    data class Error(val message: String) : ScheduleUiState()
}
