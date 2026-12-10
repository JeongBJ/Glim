package com.jeongbj.glim.book.scheduler

import com.jeongbj.glim.book.repository.BookLinkMigrationRepository
import com.jeongbj.glim.book.repository.BookRepository
import com.jeongbj.glim.external.yes24.service.Yes24Service
import com.jeongbj.glim.quote.repository.QuoteRepository
import feign.FeignException
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Component

@Component
@ConditionalOnProperty(prefix = "yes24.migration", name = ["enabled"], havingValue = "true")
class Yes24BookLinkMigrationRunner(
    private val bookRepository: BookRepository,
    private val migrationRepository: BookLinkMigrationRepository,
    private val yes24Service: Yes24Service,
    private val quoteRepository: QuoteRepository
) : ApplicationRunner {
    private val logger = KotlinLogging.logger {}

    override fun run(args: ApplicationArguments) {
        var lastBookSeq = 0L
        var scanned = 0
        var updated = 0
        var skipped = 0
        var deleted = 0
        var notFoundWithQuotes = 0
        var firstRequest = true

        while (true) {
            val books = bookRepository.findBooksWithAladinUrlsAfter(
                lastBookSeq,
                PageRequest.of(0, BATCH_SIZE)
            ).content
            if (books.isEmpty()) break

            val newUrls = linkedMapOf<Long, Pair<String, String>>()
            val booksToDelete = mutableListOf<Long>()
            books.forEach { book ->
                lastBookSeq = book.bookSeq
                scanned++
                if (!firstRequest) Thread.sleep(REQUEST_INTERVAL_MILLIS)
                firstRequest = false

                try {
                    val yes24Book = yes24Service.findByIsbn13(book.isbn13)
                    val newLink = yes24Book?.linkUrl
                    val newCover = yes24Book?.coverUrl
                    if (isYes24Url(newLink) && isYes24Url(newCover)) {
                        newUrls[book.bookSeq] = newLink!! to newCover!!
                    } else {
                        skipped++
                        logger.warn { "No usable YES24 link or cover for bookSeq=${book.bookSeq}, isbn13=${book.isbn13}" }
                    }
                } catch (e: FeignException.NotFound) {
                    if (quoteRepository.existsByBookBookSeq(book.bookSeq)) {
                        notFoundWithQuotes++
                        logger.warn {
                            "YES24 returned 404; keeping book with quotes: bookSeq=${book.bookSeq}, isbn13=${book.isbn13}"
                        }
                    } else {
                        booksToDelete += book.bookSeq
                    }
                } catch (e: Exception) {
                    skipped++
                    logger.warn(e) { "YES24 lookup failed for bookSeq=${book.bookSeq}, isbn13=${book.isbn13}" }
                }
            }

            migrationRepository.updateLinksAndCovers(newUrls)
            migrationRepository.deleteBooks(booksToDelete)
            updated += newUrls.size
            deleted += booksToDelete.size
            logger.info {
                "YES24 link/cover migration batch saved: scanned=$scanned, updated=$updated, deleted=$deleted, " +
                    "notFoundWithQuotes=$notFoundWithQuotes, skipped=$skipped"
            }
        }

        logger.info {
            "YES24 link/cover migration completed: scanned=$scanned, updated=$updated, deleted=$deleted, " +
                "notFoundWithQuotes=$notFoundWithQuotes, skipped=$skipped"
        }
    }

    private fun isYes24Url(url: String?): Boolean =
        !url.isNullOrBlank() && url.contains("yes24.com", ignoreCase = true)

    companion object {
        private const val BATCH_SIZE = 100
        private const val REQUEST_INTERVAL_MILLIS = 1_000L
    }
}
