package com.imaldi.story_app_android.data.pref

data class UserModel(
    val name: String,
    val token: String,
    val isLogin: Boolean = false
)
