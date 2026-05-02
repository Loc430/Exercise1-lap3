package com.example.newsapp

import android.content.Context
import org.tensorflow.lite.task.text.nlclassifier.NLClassifier

class SentimentAnalyzer(context: Context) {

    private val classifier: NLClassifier =
        NLClassifier.createFromFile(context, "sentiment_model.tflite")

    fun analyze(text: String): SentimentResult {
        val results = classifier.classify(text)
        var positive = 0f
        var negative = 0f
        for (category in results) {
            when (category.index) {
                0 -> positive = category.score
                1 -> negative = category.score
            }
        }
        return SentimentResult(positive, negative)
    }
}
