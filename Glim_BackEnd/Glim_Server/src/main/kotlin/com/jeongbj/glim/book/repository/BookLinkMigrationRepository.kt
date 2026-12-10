package com.jeongbj.glim.book.repository

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Repository
class BookLinkMigrationRepository(
    private val jdbcTemplate: JdbcTemplate
) {
    @Transactional
    fun updateLinksAndCovers(urlsByBookSeq: Map<Long, Pair<String, String>>) {
        if (urlsByBookSeq.isEmpty()) return

        jdbcTemplate.batchUpdate(
            "UPDATE t_book SET link_url = ?, cover_url = ? WHERE book_seq = ?",
            urlsByBookSeq.entries.toList(),
            urlsByBookSeq.size
        ) { statement, entry ->
            statement.setString(1, entry.value.first)
            statement.setString(2, entry.value.second)
            statement.setLong(3, entry.key)
        }
    }

    @Transactional
    fun deleteBooks(bookSeqs: List<Long>) {
        if (bookSeqs.isEmpty()) return

        jdbcTemplate.batchUpdate(
            "DELETE FROM t_book WHERE book_seq = ?",
            bookSeqs,
            bookSeqs.size
        ) { statement, bookSeq ->
            statement.setLong(1, bookSeq)
        }
    }
}
