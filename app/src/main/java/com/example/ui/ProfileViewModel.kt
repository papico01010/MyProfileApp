package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Profile
import com.example.data.ProfileRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * 화면에 보여줄 프로필 정보와 저장 여부를 묶은 UI 상태 데이터 클래스입니다.
 */
data class ProfileUiState(
    val name: String = DEFAULT_NAME,
    val department: String = DEFAULT_DEPARTMENT,
    val interests: String = DEFAULT_INTERESTS,
    val dream: String = DEFAULT_DREAM,
    val isSavedInDatabase: Boolean = false
) {
    // 쉼표(,)로 구분된 관심 분야 문자열을 태그 목록으로 변환합니다.
    val interestList: List<String>
        get() = interests
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf("인공지능", "앱 개발") }

    companion object {
        const val DEFAULT_NAME = "강민서"
        const val DEFAULT_DEPARTMENT = "컴퓨터공학과"
        const val DEFAULT_INTERESTS = "인공지능, 앱 개발"
        const val DEFAULT_DREAM = "공기업 전산직을 목표로 하고 있습니다"
    }
}

/**
 * UI와 Repository를 연결하고 데이터베이스 저장/삭제를 처리하는 ViewModel입니다.
 */
class ProfileViewModel(private val repository: ProfileRepository) : ViewModel() {

    val uiState: StateFlow<ProfileUiState> = repository.savedProfile
        .map { saved ->
            if (saved != null) {
                ProfileUiState(
                    name = saved.name,
                    department = saved.department,
                    interests = saved.interests,
                    dream = saved.dream,
                    isSavedInDatabase = true
                )
            } else {
                // DB에 저장된 프로필이 없으면 기본값(강민서, 컴퓨터공학과 등)을 표시합니다.
                ProfileUiState()
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ProfileUiState()
        )

    fun saveProfile(name: String, department: String, interests: String, dream: String) {
        viewModelScope.launch {
            repository.saveProfile(
                Profile(
                    id = 1,
                    name = name.trim(),
                    department = department.trim(),
                    interests = interests.trim(),
                    dream = dream.trim()
                )
            )
        }
    }

    fun deleteProfile() {
        viewModelScope.launch {
            repository.deleteProfile()
        }
    }

    class Factory(private val repository: ProfileRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
                return ProfileViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
