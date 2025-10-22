package com.andml.feedloop // <-- Make sure this matches your package name

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Post(
    val key: String? =null,
    val text: String? = null,
    val uid: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)