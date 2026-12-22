package com.imaldi.story_app_android.ui.add

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.imaldi.story_app_android.data.StoryRepository
import com.imaldi.story_app_android.data.pref.UserModel
import java.io.File

class AddStoryViewModel(private val repository: StoryRepository) : ViewModel() {

    fun getSession(): LiveData<UserModel> = repository.getSession().asLiveData()

    fun uploadStory(token: String, imageFile: File, description: String) =
        repository.uploadStory(token, imageFile, description)
}
