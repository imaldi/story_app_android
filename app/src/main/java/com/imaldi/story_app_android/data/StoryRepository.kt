package com.imaldi.story_app_android.data

import androidx.lifecycle.LiveData
import androidx.lifecycle.liveData
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.liveData
import com.google.gson.Gson
import com.imaldi.story_app_android.data.paging.StoryPagingSource
import com.imaldi.story_app_android.data.pref.UserModel
import com.imaldi.story_app_android.data.pref.UserPreference
import com.imaldi.story_app_android.data.remote.response.AddStoryResponse
import com.imaldi.story_app_android.data.remote.response.ListStoryItem
import com.imaldi.story_app_android.data.remote.response.LoginResponse
import com.imaldi.story_app_android.data.remote.response.RegisterResponse
import com.imaldi.story_app_android.data.remote.response.StoryResponse
import com.imaldi.story_app_android.data.remote.retrofit.ApiService
import kotlinx.coroutines.flow.Flow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.File

class StoryRepository private constructor(
    private val apiService: ApiService,
    private val userPreference: UserPreference
) {

    fun register(name: String, email: String, password: String): LiveData<ResultState<RegisterResponse>> =
        liveData {
            emit(ResultState.Loading)
            try {
                val response = apiService.register(name, email, password)
                emit(ResultState.Success(response))
            } catch (e: HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                val errorResponse = Gson().fromJson(errorBody, RegisterResponse::class.java)
                emit(ResultState.Error(errorResponse?.message ?: e.message()))
            } catch (e: Exception) {
                emit(ResultState.Error(e.message ?: "Registration failed"))
            }
        }

    fun login(email: String, password: String): LiveData<ResultState<LoginResponse>> =
        liveData {
            emit(ResultState.Loading)
            try {
                val response = apiService.login(email, password)
                val result = response.loginResult
                if (result != null && !result.token.isNullOrEmpty()) {
                    userPreference.saveSession(
                        UserModel(
                            name = result.name.orEmpty(),
                            token = result.token,
                            isLogin = true
                        )
                    )
                }
                emit(ResultState.Success(response))
            } catch (e: HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                val errorResponse = Gson().fromJson(errorBody, LoginResponse::class.java)
                emit(ResultState.Error(errorResponse?.message ?: e.message()))
            } catch (e: Exception) {
                emit(ResultState.Error(e.message ?: "Login failed"))
            }
        }

    fun getStories(token: String): LiveData<PagingData<ListStoryItem>> {
        return Pager(
            config = PagingConfig(
                pageSize = 5
            ),
            pagingSourceFactory = {
                StoryPagingSource(apiService, token)
            }
        ).liveData
    }

    fun getStoriesWithLocation(token: String): LiveData<ResultState<List<ListStoryItem>>> =
        liveData {
            emit(ResultState.Loading)
            try {
                val response = apiService.getStoriesWithLocation("Bearer $token")
                emit(ResultState.Success(response.listStory))
            } catch (e: HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                val errorResponse = Gson().fromJson(errorBody, StoryResponse::class.java)
                emit(ResultState.Error(errorResponse?.message ?: e.message()))
            } catch (e: Exception) {
                emit(ResultState.Error(e.message ?: "Failed to load story locations"))
            }
        }

    fun uploadStory(
        token: String,
        imageFile: File,
        description: String,
        lat: Double? = null,
        lon: Double? = null
    ): LiveData<ResultState<AddStoryResponse>> = liveData {
        emit(ResultState.Loading)
        try {
            val requestBody = description.toRequestBody("text/plain".toMediaType())
            val latBody = lat?.toString()?.toRequestBody("text/plain".toMediaType())
            val lonBody = lon?.toString()?.toRequestBody("text/plain".toMediaType())
            val requestImageFile = imageFile.asRequestBody("image/jpeg".toMediaType())
            val multipartBody = MultipartBody.Part.createFormData(
                "photo",
                imageFile.name,
                requestImageFile
            )
            val response = apiService.uploadStory(
                "Bearer $token",
                multipartBody,
                requestBody,
                latBody,
                lonBody
            )
            emit(ResultState.Success(response))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorResponse = Gson().fromJson(errorBody, AddStoryResponse::class.java)
            emit(ResultState.Error(errorResponse?.message ?: e.message()))
        } catch (e: Exception) {
            emit(ResultState.Error(e.message ?: "Upload failed"))
        }
    }

    fun getSession(): Flow<UserModel> = userPreference.getSession()

    suspend fun logout() {
        userPreference.logout()
    }

    companion object {
        @Volatile
        private var instance: StoryRepository? = null

        fun getInstance(
            apiService: ApiService,
            userPreference: UserPreference
        ): StoryRepository =
            instance ?: synchronized(this) {
                instance ?: StoryRepository(apiService, userPreference)
            }.also { instance = it }
    }
}
