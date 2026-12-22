package com.imaldi.story_app_android.di

import android.content.Context
import com.imaldi.story_app_android.data.StoryRepository
import com.imaldi.story_app_android.data.pref.UserPreference
import com.imaldi.story_app_android.data.pref.dataStore
import com.imaldi.story_app_android.data.remote.retrofit.ApiConfig

object Injection {
    fun provideRepository(context: Context): StoryRepository {
        val pref = UserPreference.getInstance(context.dataStore)
        val apiService = ApiConfig.getApiService()
        return StoryRepository.getInstance(apiService, pref)
    }
}
