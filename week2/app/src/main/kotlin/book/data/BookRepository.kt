package com.stateoftheapp.shelf.book.data

import kotlinx.coroutines.flow.Flow

// The books of Google Books, for the whole app.
// api: how the app talks to Google Books. dao: the copies on the phone.
class BookRepository(
    private val api: GoogleBooksApi,
    private val dao: CopyDao,
) {

    // The copy of the search with this text; null: there is no copy.
    suspend fun searchCopy(query: String): SearchCopy? {
        return dao.search(query)
    }

    // The books that Google Books finds for this query; a book with no title is left out.
    // A copy of the search stays on the phone.
    suspend fun search(query: String, limit: Int): List<Book> {
        val response = api.volumes(
            query = query,
            limit = limit,
        )
        val books = response.items
            .map { it.toBook() }
            .filter { it.title.isNotEmpty() }
        if (books.isNotEmpty()) {
            val copy = SearchCopy(
                text = query,
                books = books,
                savedAt = System.currentTimeMillis(),
            )
            dao.saveSearch(copy)
            dao.deleteOldSearches()
        }
        return books
    }

    // The copy of the book with this id; null: there is no copy.
    fun bookCopy(id: String): Flow<BookCopy?> {
        return dao.book(id)
    }

    // The book with this id, from Google Books. Its copy stays on the phone.
    suspend fun book(id: String): Book {
        val book = api.volume(id).toBook()
        val copy = book.toBookCopy(savedAt = System.currentTimeMillis())
        dao.saveBook(copy)
        return book
    }
}
