package com.example.newsapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import androidx.paging.map
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NewsViewModel(application: Application) : AndroidViewModel(application) {

    private val analyzer = SentimentAnalyzer(application)
    private val apiKey = "e1fe2a2275b14f3da8d0942349780ee3"

    val sentimentHistory = mutableListOf<Float>()

    private val pager = Pager(
        config = PagingConfig(pageSize = 20),
        pagingSourceFactory = {
            NewsPagingSource(RetrofitInstance.api, analyzer, apiKey)
        }
    )

    val articles: Flow<PagingData<ArticleWithSentiment>> = pager.flow
        .cachedIn(viewModelScope)

    val positiveArticles: Flow<PagingData<ArticleWithSentiment>> = pager.flow
        .map { pagingData ->
            pagingData
                .map { item ->
                    sentimentHistory.add(item.sentiment.positive)
                    item
                }
        }
        .cachedIn(viewModelScope)
}
