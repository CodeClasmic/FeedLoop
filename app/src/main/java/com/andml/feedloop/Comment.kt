package com.andml.feedloop

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Comment(
    val text: String? = null,
    val uid: String? = null,
    @ServerTimestamp val timestamp: Date? = null
)