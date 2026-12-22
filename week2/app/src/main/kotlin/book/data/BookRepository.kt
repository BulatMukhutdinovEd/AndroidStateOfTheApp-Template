package com.stateoftheapp.shelf.book.data

import kotlinx.coroutines.flow.Flow

// The books of Google Books, for the whole app.
// api: how the app talks to Google Books.
// TODO(step 3): Keep a copy of each opened book on the phone.
//  BookRepository gets one more private property in its constructor, dao: CopyDao.
//  In AppContainer, pass the CopyDao of the database to BookRepository.
//  book(id) also saves a copy of the book before it returns the book; savedAt is the time now.
//  Add a function bookCopy(id: String) that returns a Flow<BookCopy?>: the copy with this id, from the DAO.
//  Hint: toBookCopy(…) in BookCopy.kt makes a copy from a book.
//  System.currentTimeMillis() is the time now.
//  Done when: the project builds.
class BookRepository(private val api: GoogleBooksApi) {

    // The books that Google Books finds for this query; a book with no title is left out.
    suspend fun search(query: String, limit: Int): List<Book> {
        val response = api.volumes(
            query = query,
            limit = limit,
        )
        return response.items
            .map { it.toBook() }
            .filter { it.title.isNotEmpty() }
    }

    // The book with this id, from Google Books.
    suspend fun book(id: String): Book {
        val book = api.volume(id).toBook()
        return book
    }
}
