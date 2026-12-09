package com.jeongbj.glim.external.yes24.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "yes24")
data class Yes24Properties(
    val apiKey: String = "",
    val categoryId: String = "001"
)
