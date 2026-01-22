package com.ofppt.istak.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ofppt.istak.data.model.ScheduleData
import com.ofppt.istak.data.repository.StagiaireRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExamScheduleViewModel @Inject constructor(
    private val repository: StagiaireRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ScheduleUiState>(ScheduleUiState.Loading)
    val uiState: StateFlow<ScheduleUiState> = _uiState

    init {
        loadSchedule()
    }

    fun loadSchedule() {
        viewModelScope.launch {
            _uiState.value = ScheduleUiState.Loading
            try {
                val response = repository.getExamSchedule()
                if (response.isSuccessful && response.body() != null) {
                    _uiState.value = ScheduleUiState.Success(response.body()!!.data)
                } else {
                    _uiState.value = ScheduleUiState.Error("Erreur de chargement du calendrier des examens")
                }
            } catch (e: Exception) {
                _uiState.value = ScheduleUiState.Error("Erreur réseau: ${e.message}")
            }
        }
    }
}
