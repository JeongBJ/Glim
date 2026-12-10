package com.jeongbj.glim.external.yes24.service

import com.jeongbj.glim.external.yes24.client.Yes24Client
import com.jeongbj.glim.external.yes24.config.Yes24Properties
import com.jeongbj.glim.external.yes24.dto.Yes24Item
import com.jeongbj.glim.external.yes24.dto.Yes24Response
import com.jeongbj.glim.external.yes24.type.Yes24ItemListType
import org.springframework.stereotype.Service

@Service
class Yes24Service(
    private val yes24Client: Yes24Client,
    private val properties: Yes24Properties
) {
    fun search(query: String, category: String = "BOOK"): List<Yes24Item> =
        yes24Client.itemList(query = query, page = 1, pageSize = 100, category = category).items()

    fun findByIsbn13(isbn13: String): Yes24Item? =
        yes24Client.itemDetail(query = isbn13).items().firstOrNull()

    fun getItemList(type: Yes24ItemListType): List<Yes24Item> = when (type) {
        Yes24ItemListType.BEST_SELLER ->
            yes24Client.bestseller(properties.categoryId, page = 1, pageSize = 100).items()
        Yes24ItemListType.NEW_PRODUCTS ->
            yes24Client.newProducts(properties.categoryId, page = 1, pageSize = 100).items()
    }

    private fun Yes24Response.items(): List<Yes24Item> {
        check(success) { "YES24 API error ($errorCode): $message" }
        return data?.items.orEmpty()
    }
}
