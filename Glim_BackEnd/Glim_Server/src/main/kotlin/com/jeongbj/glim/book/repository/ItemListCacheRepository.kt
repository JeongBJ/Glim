package com.jeongbj.glim.book.repository

import com.jeongbj.glim.book.dto.BookResponse
import com.jeongbj.glim.external.yes24.type.Yes24ItemListType
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Repository
import tools.jackson.databind.ObjectMapper
import tools.jackson.module.kotlin.readValue
import java.time.Duration

@Repository
class ItemListCacheRepository (
    private val redisTemplate: StringRedisTemplate,
    private val objectMapper: ObjectMapper
) {
    fun get(queryType: Yes24ItemListType): List<BookResponse>? {
        val value = redisTemplate.opsForValue().get(getKey(queryType)) ?: return null
        return objectMapper.readValue(value)
    }

    fun save(queryType: Yes24ItemListType, value: List<BookResponse>) {
        redisTemplate.opsForValue().set(
            getKey(queryType),
            objectMapper.writeValueAsString(value),
            Duration.ofDays(2)
        )
    }

    fun clear() {
        Yes24ItemListType.entries.forEach {
            redisTemplate.delete(getKey(it))
        }
    }

    private fun getKey(queryType: Yes24ItemListType)
            : String {
        return "book:item:${queryType.value}"
    }
}
