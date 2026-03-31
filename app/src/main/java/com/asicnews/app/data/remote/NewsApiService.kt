package com.asicnews.app.data.remote

import retrofit2.http.GET
import retrofit2.http.Url

interface NewsApiService {
    @GET
    suspend fun getRssFeed(@Url url: String): RssFeed
}
