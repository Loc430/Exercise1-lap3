package com.example.newsapp

import androidx.paging.PagingSource
import androidx.paging.PagingState

class NewsPagingSource(
    private val service: NewsApiService,
    private val analyzer: SentimentAnalyzer,
    private val apiKey: String
) : PagingSource<Int, ArticleWithSentiment>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, ArticleWithSentiment> {
        val page = params.key ?: 1
        return try {
            val response = service.getArticles(
                query = "android",
                pageSize = params.loadSize,
                page = page,
                apiKey = apiKey
            )

            val articlesWithSentiment = response.articles.map { article ->
                val text = article.content ?: article.title
                val sentiment = analyzer.analyze(text)
                ArticleWithSentiment(article, sentiment)
            }

            val nextKey = if (page * params.loadSize < response.totalResults) page + 1 else null
            val prevKey = if (page == 1) null else page - 1

            LoadResult.Page(
                data = articlesWithSentiment,
                prevKey = prevKey,
                nextKey = nextKey
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, ArticleWithSentiment>): Int? {
        return state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
        }
    }
}
