package com.example.newsapp

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import java.text.SimpleDateFormat
import java.util.Locale

class NewsAdapter :
    PagingDataAdapter<ArticleWithSentiment, NewsAdapter.NewsViewHolder>(DIFF_CALLBACK) {

    class NewsViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val thumbnail: ImageView = view.findViewById(R.id.imgThumbnail)
        val title: TextView = view.findViewById(R.id.tvTitle)
        val description: TextView = view.findViewById(R.id.tvDescription)
        val source: TextView = view.findViewById(R.id.tvSource)
        val time: TextView = view.findViewById(R.id.tvTime)
        val sentimentStrip: View = view.findViewById(R.id.sentimentStrip)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_article, parent, false)
        return NewsViewHolder(view)
    }

    override fun onBindViewHolder(holder: NewsViewHolder, position: Int) {
        val item = getItem(position) ?: return
        val article = item.article
        val sentiment = item.sentiment

        holder.title.text = article.title
        holder.description.text = article.content?.take(100) ?: ""
        holder.source.text = "Source"
        holder.time.text = formatTime(article.publishedAt)

        holder.thumbnail.load(article.urlToImage) {
            placeholder(R.drawable.ic_placeholder)
            error(R.drawable.ic_placeholder)
            transformations(RoundedCornersTransformation(8f))
        }

        val color = if (sentiment.positive > sentiment.negative) Color.GREEN else Color.RED
        val bgColor = Color.argb(51, Color.red(color), Color.green(color), Color.blue(color))
        holder.itemView.setBackgroundColor(bgColor)
        holder.sentimentStrip.setBackgroundColor(color)
    }

    private fun formatTime(isoTime: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
            val date = parser.parse(isoTime) ?: return isoTime
            val formatter = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
            formatter.format(date)
        } catch (e: Exception) {
            isoTime
        }
    }

    companion object {
        private val DIFF_CALLBACK =
            object : DiffUtil.ItemCallback<ArticleWithSentiment>() {
                override fun areItemsTheSame(
                    oldItem: ArticleWithSentiment,
                    newItem: ArticleWithSentiment
                ): Boolean = oldItem.article.title == newItem.article.title

                override fun areContentsTheSame(
                    oldItem: ArticleWithSentiment,
                    newItem: ArticleWithSentiment
                ): Boolean = oldItem == newItem
            }
    }
}
