package com.imaldi.story_app_android.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.imaldi.story_app_android.data.StoryRepository
import com.imaldi.story_app_android.data.pref.UserModel
import kotlinx.coroutines.launch

class MainViewModel(private val repository: StoryRepository) : ViewModel() {

    fun getSession(): LiveData<UserModel> = repository.getSession().asLiveData()

    fun getStories(token: String) = repository.getStories(token)

    fun logout() {
        viewModelScope.launch {
            repository.logout()
        }
    }
}
