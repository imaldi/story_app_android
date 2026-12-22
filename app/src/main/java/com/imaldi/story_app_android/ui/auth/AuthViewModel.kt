package com.imaldi.story_app_android.ui.auth

import androidx.lifecycle.ViewModel
import com.imaldi.story_app_android.data.StoryRepository

class AuthViewModel(private val repository: StoryRepository) : ViewModel() {

    fun login(email: String, password: String) = repository.login(email, password)

    fun register(name: String, email: String, password: String) =
        repository.register(name, email, password)
}
