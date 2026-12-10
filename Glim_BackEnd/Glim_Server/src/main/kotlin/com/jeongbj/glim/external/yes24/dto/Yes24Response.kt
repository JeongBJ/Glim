package com.jeongbj.glim.external.yes24.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

@JsonIgnoreProperties(ignoreUnknown = true)
data class Yes24Response(
    val success: Boolean,
    val message: String? = null,
    val data: Yes24Data? = null,
    val errorCode: String? = null
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Yes24Data(
    val items: List<Yes24Item> = emptyList()
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Yes24Item(
    val title: String,
    val author: String,
    val publisher: String,
    val isbn13: String,
    @JsonProperty("salePrice") val priceSales: Int,
    @JsonProperty("publishDate") val pubDate: String,
    @JsonProperty("cover") val coverUrl: String,
    @JsonProperty("link") val originalLinkUrl: String,
    @JsonProperty("addOnLink") val addOnLink: String? = null,
    val goodsType: String? = null,
    val contentDetail: Yes24ContentDetail? = null
) {
    val linkUrl: String
        get() = addOnLink?.takeIf { it.isNotBlank() } ?: originalLinkUrl
    val description: String? get() = contentDetail?.bookIntroduction
    val translator: String? get() = null
}

@JsonIgnoreProperties(ignoreUnknown = true)
data class Yes24ContentDetail(
    val bookIntroduction: String? = null
)
