package com.example.networkmcq.models

import java.io.Serializable

data class Question(
    val id: Int,
    val question: String,
    val options: List<String>
) : Serializable
