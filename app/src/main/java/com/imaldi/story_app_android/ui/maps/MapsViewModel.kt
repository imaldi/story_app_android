package com.imaldi.story_app_android.ui.maps

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.imaldi.story_app_android.data.StoryRepository
import com.imaldi.story_app_android.data.pref.UserModel

class MapsViewModel(private val repository: StoryRepository) : ViewModel() {

    fun getSession(): LiveData<UserModel> = repository.getSession().asLiveData()

    fun getStoriesWithLocation(token: String) = repository.getStoriesWithLocation(token)
}
