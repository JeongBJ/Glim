package com.jeongbj.glim.book.repository

import com.jeongbj.glim.book.dto.BookResponse
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Repository
import tools.jackson.databind.ObjectMapper
import tools.jackson.module.kotlin.readValue
import java.time.Duration

@Repository
class SearchCacheRepository(
    private val redisTemplate: StringRedisTemplate,
    private val objectMapper: ObjectMapper
) {
    fun get(query: String, category: String): List<BookResponse>? {
        val value = redisTemplate.opsForValue().get(getKey(query, category)) ?: return null
        return objectMapper.readValue(value)
    }

    fun save(query: String, category: String, value: List<BookResponse>) {
        redisTemplate.opsForValue().set(
            getKey(query, category),
            objectMapper.writeValueAsString(value),
            Duration.ofDays(7)
        )
    }

    private fun getKey(query: String, category: String)
    : String {
        return "book:search:${query.lowercase().trim()}:$category"
    }
}
