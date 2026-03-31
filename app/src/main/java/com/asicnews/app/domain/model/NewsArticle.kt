package com.asicnews.app.domain.model

data class NewsArticle(
    val id: String,
    val title: String,
    val description: String,
    val link: String,
    val pubDate: String,
    val source: String,
    val imageUrl: String? = null
)
