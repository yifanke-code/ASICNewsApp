package com.asicnews.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NewsDao {
    @Query("SELECT * FROM news_articles ORDER BY fetchedAt DESC")
    fun getAllNews(): Flow<List<NewsArticleEntity>>

    @Query("SELECT * FROM news_articles ORDER BY fetchedAt DESC LIMIT :limit")
    fun getLatestNews(limit: Int): Flow<List<NewsArticleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(articles: List<NewsArticleEntity>)

    @Query("DELETE FROM news_articles WHERE fetchedAt < :threshold")
    suspend fun deleteOldArticles(threshold: Long)

    @Query("DELETE FROM news_articles")
    suspend fun deleteAll()
}
