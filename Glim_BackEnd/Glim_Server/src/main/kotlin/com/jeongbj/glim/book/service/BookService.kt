package com.jeongbj.glim.book.service

import com.jeongbj.glim.book.dto.BookDetailResponse
import com.jeongbj.glim.book.dto.BookItemListResponse
import com.jeongbj.glim.book.dto.BookRankResponse
import com.jeongbj.glim.book.dto.BookResponse
import com.jeongbj.glim.book.entity.Book
import com.jeongbj.glim.book.mapper.toDetailResponse
import com.jeongbj.glim.book.mapper.toEntity
import com.jeongbj.glim.book.mapper.toResponse
import com.jeongbj.glim.book.repository.BookRepository
import com.jeongbj.glim.book.repository.ItemListCacheRepository
import com.jeongbj.glim.book.repository.SearchCacheRepository
import com.jeongbj.glim.book.repository.SearchRankRepository
import com.jeongbj.glim.common.extention.toPagingResult
import com.jeongbj.glim.common.response.PagingResult
import com.jeongbj.glim.external.yes24.service.Yes24Service
import com.jeongbj.glim.external.yes24.type.Yes24ItemListType
import com.jeongbj.glim.like.repository.LikeRepository
import com.jeongbj.glim.quote.mapper.toQuoteRankResponse
import com.jeongbj.glim.quote.repository.QuoteRankingRepository
import com.jeongbj.glim.quote.repository.QuoteRepository
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class BookService(
    private val bookRepository: BookRepository,
    private val searchCacheRepository: SearchCacheRepository,
    private val likeRepository: LikeRepository,
    private val searchRankRepository: SearchRankRepository,
    private val quoteRepository: QuoteRepository,
    private val quoteRankingRepository: QuoteRankingRepository,
    private val itemListCacheRepository: ItemListCacheRepository,
    private val yes24Service: Yes24Service,
) {

    fun searchBook(query: String, category: String, pageable: Pageable)
    : PagingResult<BookResponse> {
        searchCacheRepository.get(query, category)?.let { cached ->
            increaseRank(query)
            return cached.toPagingResult(pageable)
        }

        val yes24Books = yes24Service.search(query, category)
            .map { it.toEntity() }
        saveNewBooks(yes24Books)
        val response = yes24Books.map { it.toResponse() }
        searchCacheRepository.save(query, category, response)
        increaseRank(query)
        return response.toPagingResult(pageable)
    }

    fun getHomeItemList(): BookItemListResponse {
        val bestSeller = getItemList(Yes24ItemListType.BEST_SELLER)
        val newSpecial = getItemList(Yes24ItemListType.NEW_PRODUCTS)
        val quotesSeq = quoteRankingRepository.getTop20()
        val quotes = quoteRepository.findAllById(quotesSeq).map {
            it.toQuoteRankResponse()
        }


        return BookItemListResponse(
            bestSeller = bestSeller,
            editorChoice = emptyList(),
            newSpecial = newSpecial,
            todayQuotes = quotes,
        )
    }

    fun clearHomeItemList() {
        itemListCacheRepository.clear()
    }

    fun searchBookByIsbn13(isbn13: String, userSeq: Long): BookDetailResponse? {
        val book = bookRepository.findByIsbn13(isbn13)?: run {
            val newBook = yes24Service.findByIsbn13(isbn13)?.toEntity() ?: return null
            bookRepository.save(newBook)
        }
        val likeQuoteSet = likeRepository.findLikedQuoteIds(userSeq, book.bookSeq)
            .toSet()

        val quotes = quoteRepository.findByBookBookSeqOrderByNumLikesDescNumViewsDesc(book.bookSeq)
        increaseRank(book.title)
        return book.toDetailResponse(likeQuoteSet, quotes)
    }

    fun getSearchRankTop10(): List<BookRankResponse> {
        return searchRankRepository.getTop10()
    }

    private fun saveNewBooks(books: List<Book>): List<Book> {
        val existingIsbn13s = bookRepository.findAllByIsbn13In(books.map { it.isbn13 })
            .map { it.isbn13 }.toSet()
        val newBooks = books.distinctBy { it.isbn13 }.filter { it.isbn13 !in existingIsbn13s }
        if (newBooks.isNotEmpty()) bookRepository.saveAll(newBooks)
        return books
    }

    private fun increaseRank(query: String) {
        searchRankRepository.increase(query)
    }

    private fun getItemList(type: Yes24ItemListType): List<BookResponse> {
        itemListCacheRepository.get(type)?.let {
            return it
        }
        val newBooks = yes24Service.getItemList(type)
        val entities = newBooks.map { it.toEntity() }
        saveNewBooks(entities)
        val response = entities.map { it.toResponse() }
        itemListCacheRepository.save(type, response)
        return response
    }
}
