package com.jeongbj.glim.external.aladin.dto.response

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty

data class AladinItemResponse @JsonCreator constructor(
    @JsonProperty("title")
    val title: String,

    @JsonProperty("link")
    val linkUrl: String,

    @JsonProperty("cover")
    val coverUrl: String,

    @JsonProperty("author")
    val author: String,

    @JsonProperty("translator")
    val translator: String? = null,

    @JsonProperty("isbn13")
    val isbn13: String,

    @JsonProperty("description")
    val description: String? = null,

    @JsonProperty("pubDate")
    val pubDate: String,

    @JsonProperty("priceSales")
    val priceSales: Int,

    @JsonProperty("categoryId")
    val categoryId: Int,

    @JsonProperty("categoryName")
    val categoryName: String,

    @JsonProperty("publisher")
    val publisher: String
)