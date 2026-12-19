package com.stateoftheapp.shelf

// The books of Google Books, for the whole app.
// api: how the app talks to Google Books.
class BookRepository(private val api: GoogleBooksApi) {

    // TODO(step 10): Move the request for books here from HomeViewModel.
    //  Add a suspend function search(query: String, limit: Int) that returns a List<Book>:
    //  the books of api.volumes(…), each one made with toBook(), without the books with no title.
    //  In AppContainer, add a property bookRepository: a BookRepository with GoogleBooks.api.
    //  Look at: loadRow of HomeViewModel.
    //  Done when: the project builds.
}
