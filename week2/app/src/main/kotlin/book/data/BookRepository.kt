package com.stateoftheapp.shelf.book.data

// The books of Google Books, for the whole app.
// api: how the app talks to Google Books.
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

    // The book with this id.
    suspend fun book(id: String): Book {
        return api.volume(id).toBook()
    }
}
