package com.asicnews.app.data.repository

import com.asicnews.app.data.local.NewsArticleEntity
import com.asicnews.app.data.local.NewsDao
import com.asicnews.app.data.remote.NewsApiService
import com.asicnews.app.domain.model.NewsArticle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NewsRepository @Inject constructor(
    private val apiService: NewsApiService,
    private val newsDao: NewsDao
) {
    // RSS feed sources for ASIC news
    private val rssSources = listOf(
        "https://news.google.com/rss/search?q=ASIC+chip&hl=en-US&gl=US&ceid=US:en" to "Google News",
        "https://news.google.com/rss/search?q=AMD+GPU+ASIC&hl=en-US&gl=US&ceid=US:en" to "Google News",
        "https://www.anandtech.com/home/rss" to "AnandTech",
        "https://www.techpowerup.com/rss/" to "TechPowerUp"
    )

    fun getNews(): Flow<List<NewsArticle>> {
        return newsDao.getAllNews().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun fetchAndStoreNews() {
        val allArticles = mutableListOf<NewsArticleEntity>()

        for ((url, sourceName) in rssSources) {
            try {
                val feed = apiService.getRssFeed(url)
                val articles = feed.channel?.items?.mapNotNull { item ->
                    item.title?.let { title ->
                        NewsArticleEntity(
                            id = generateId(title + (item.link ?: "")),
                            title = title.trim(),
                            description = item.description?.trim()
                                ?.replace(Regex("<[^>]*>"), "")
                                ?.take(300) ?: "",
                            link = item.link ?: "",
                            pubDate = item.pubDate ?: "",
                            source = sourceName,
                            imageUrl = if (item.enclosure?.type?.startsWith("image") == true)
                                item.enclosure.url else null,
                            fetchedAt = System.currentTimeMillis()
                        )
                    }
                } ?: emptyList()
                allArticles.addAll(articles)
            } catch (e: Exception) {
                // Log error, continue with other sources
                e.printStackTrace()
            }
        }

        if (allArticles.isNotEmpty()) {
            newsDao.insertAll(allArticles)
            // Keep only articles from last 7 days
            val threshold = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000L)
            newsDao.deleteOldArticles(threshold)
        }
    }

    private fun generateId(input: String): String {
        val bytes = MessageDigest.getInstance("MD5").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun NewsArticleEntity.toDomain() = NewsArticle(
        id = id,
        title = title,
        description = description,
        link = link,
        pubDate = pubDate,
        source = source,
        imageUrl = imageUrl
    )
}
