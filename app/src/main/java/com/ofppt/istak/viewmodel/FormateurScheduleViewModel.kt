package com.ofppt.istak.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ofppt.istak.data.model.ScheduleData
import com.ofppt.istak.data.repository.FormateurRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FormateurScheduleViewModel @Inject constructor(
    private val repository: FormateurRepository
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
                val response = repository.getProfSchedule(week)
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
