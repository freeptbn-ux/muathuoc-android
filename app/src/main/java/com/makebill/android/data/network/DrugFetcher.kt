package com.makebill.android.data.network

import android.content.Context
import com.makebill.android.data.model.DrugInfo
import com.makebill.android.data.parser.DrugParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException

class DrugFetcher(private val context: Context) {
    private val client = OkHttpClient.Builder().build()
    private val USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"

    suspend fun fetchAndParse(urlInput: String): DrugInfo = withContext(Dispatchers.IO) {
        val trimmed = urlInput.trim()
        val htmlContent = if (trimmed.startsWith("file:///android_asset/")) {
            val assetPath = trimmed.substring("file:///android_asset/".length)
            context.assets.open(assetPath).use { it.bufferedReader().readText() }
        } else if (trimmed.startsWith("file://")) {
            val filePath = trimmed.substring("file://".length)
            File(filePath).inputStream().use { it.bufferedReader().readText() }
        } else if (trimmed.startsWith("/") || File(trimmed).exists()) {
            File(trimmed).inputStream().use { it.bufferedReader().readText() }
        } else {
            val request = Request.Builder()
                .url(trimmed)
                .header("User-Agent", USER_AGENT)
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("Unexpected HTTP code: ${response.code}")
                response.body?.string() ?: throw IOException("Empty response body")
            }
        }
        DrugParser.parseDrugInfo(htmlContent)
    }
}
