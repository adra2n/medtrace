package com.yy.medtrace.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yy.medtrace.data.model.FamilyMember
import com.yy.medtrace.data.model.MedicalRecord
import com.yy.medtrace.data.repository.MemberRepository
import com.yy.medtrace.data.repository.RecordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
@RequiresApi(Build.VERSION_CODES.O)
class RecordDetailViewModel @Inject constructor(
    private val recordRepository: RecordRepository,
    private val memberRepository: MemberRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecordDetailUiState())
    val uiState: StateFlow<RecordDetailUiState> = _uiState.asStateFlow()

    private var loadedId: Long = -1

    fun load(recordId: Long) {
        if (loadedId == recordId && _uiState.value.record != null) return
        loadedId = recordId
        viewModelScope.launch {
            val record = recordRepository.getRecordById(recordId)
            val member = record?.let { r ->
                memberRepository.getAllMembers().firstOrNull()
                    ?.firstOrNull { it.id == r.patientId }
            }
            _uiState.update { it.copy(record = record, member = member, isLoading = false) }
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val record = _uiState.value.record ?: return
        viewModelScope.launch {
            recordRepository.delete(record)
            onDeleted()
        }
    }
}

data class RecordDetailUiState(
    val record: MedicalRecord? = null,
    val member: FamilyMember? = null,
    val isLoading: Boolean = true
)
