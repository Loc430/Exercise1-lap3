package com.example.newsapp

data class NewsResponse(
    val articles: List<Article>,
    val totalResults: Int
)

data class Article(
    val title: String,
    val content: String?,
    val urlToImage: String?,
    val publishedAt: String
)

data class ArticleWithSentiment(
    val article: Article,
    val sentiment: SentimentResult
)

data class SentimentResult(
    val positive: Float,
    val negative: Float
)
