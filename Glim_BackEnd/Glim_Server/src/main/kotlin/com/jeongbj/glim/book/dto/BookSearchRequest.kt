package com.jeongbj.glim.book.dto

data class BookSearchRequest(
    val query: String,
    val category: String = "BOOK",
    val page: Int,
    val size: Int
)
