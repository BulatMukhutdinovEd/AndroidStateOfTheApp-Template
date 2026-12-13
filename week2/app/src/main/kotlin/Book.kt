package com.stateoftheapp.shelf

// A book of the search. The cover is a colour and a letter until the real covers come.
data class Book(
    val id: String,
    val title: String,
    val author: String,
    val year: Int,
    val cover: Long,
    val ink: Long,
)
