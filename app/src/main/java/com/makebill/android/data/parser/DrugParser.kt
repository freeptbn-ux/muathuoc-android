package com.makebill.android.data.parser

import com.makebill.android.data.model.DrugInfo
import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import java.io.IOException

object DrugParser {
    private val client = OkHttpClient.Builder().build()
    private const val USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"

    private val fallbackRegex = Regex("(?i)(?:Quy cách đóng gói|Đóng gói)\\s*:\\s*([^.\\n\\r]+)")
    private val tagRegex = Regex("<[^>]*>")
    private val spaceRegex = Regex("\\s+")

    fun fetchDrugInfo(url: String): DrugInfo {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Unexpected code $response")
            val html = response.body?.string() ?: throw IOException("Empty body")
            return parseDrugInfo(html)
        }
    }

    fun parseDrugInfo(htmlContent: String): DrugInfo {
        val doc = Jsoup.parse(htmlContent)

        // 1. Trích xuất Tên Thuốc (Drug Name)
        var nameNode = doc.select("h1").firstOrNull()
        if (nameNode == null) {
            nameNode = doc.select(".product-name, .entry-title, .title-detail").firstOrNull()
        }
        val name = if (nameNode != null) {
            cleanHTMLAndWhitespace(nameNode.text())
        } else {
            throw IllegalArgumentException("could not find drug name in DOM structure")
        }

        // 2. Trích xuất Quy Cách Đóng Gói (Quy Cách)
        var quyCach = ""

        // Chiến lược 1: Tìm kiếm trong Bảng Thuộc Tính (tr -> td)
        val rows = doc.select("tr")
        for (row in rows) {
            val cells = row.select("td")
            if (cells.size >= 2) {
                val firstCellText = cells[0].text().trim().lowercase()
                if (firstCellText.contains("quy cách đóng gói") || firstCellText == "đóng gói") {
                    quyCach = cells[1].text()
                    break
                }
            }
        }

        // Chiến lược 2: Nếu chưa tìm thấy bảng, tìm trong danh sách li hoặc đoạn văn p có nhãn inline
        if (quyCach.isEmpty()) {
            val elements = doc.select("li, p, div, span")
            for (element in elements) {
                // Chỉ xử lý các thẻ lá (leaf nodes) hoặc gần lá, tránh container lớn
                if (element.children().select("p, li").isNotEmpty()) {
                    continue
                }

                val txt = element.text()
                val lowerTxt = txt.lowercase()
                if (lowerTxt.contains("quy cách đóng gói") || (lowerTxt.contains("đóng gói") && lowerTxt.contains(":"))) {
                    val parts = txt.split(":")
                    if (parts.size >= 2) {
                        quyCach = parts.subList(1, parts.size).joinToString(":")
                        break
                    }
                }
            }
        }

        // Chiến lược 3: Fallback Regex thông minh trên văn bản tự do nếu DOM traversal quá sâu
        if (quyCach.isEmpty()) {
            val plainText = doc.text()
            val match = fallbackRegex.find(plainText)
            if (match != null && match.groupValues.size >= 2) {
                quyCach = match.groupValues[1]
            }
        }

        if (quyCach.isEmpty()) {
            throw IllegalArgumentException("could not find packing details (Quy cách đóng gói)")
        }

        val cleanQuyCach = cleanHTMLAndWhitespace(quyCach)

        // 3. Trích xuất Thương hiệu (Brand)
        var brand = ""
        val brandNode = doc.select("#cs-thuong-hieu").firstOrNull()
        if (brandNode != null) {
            val cells = brandNode.select("td")
            brand = if (cells.size >= 2) {
                cells[1].text()
            } else {
                brandNode.text()
            }
        } else {
            for (row in rows) {
                val cells = row.select("td")
                if (cells.size >= 2) {
                    val firstCellText = cells[0].text().trim().lowercase()
                    if (firstCellText.contains("thương hiệu") || firstCellText == "brand") {
                        brand = cells[1].text()
                        break
                    }
                }
            }
        }

        val finalBrand = if (brand.isNotEmpty()) {
            val parts = brand.split(",")
            var b = parts[0].trim()
            b = cleanHTMLAndWhitespace(b)
            if (b == "Dược phẩm An Thiên (A.T PHARMA CORP)") {
                b = "An Thiên"
            }
            b
        } else {
            "N/A"
        }

        return DrugInfo(name, finalBrand, cleanQuyCach)
    }

    fun cleanHTMLAndWhitespace(input: String): String {
        var cleaned = input.replace("&nbsp;", " ", ignoreCase = true)
        cleaned = tagRegex.replace(cleaned, "")
        cleaned = cleaned.trim()
        cleaned = spaceRegex.replace(cleaned, " ")
        return cleaned
    }
}
