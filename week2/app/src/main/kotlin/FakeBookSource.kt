package com.stateoftheapp.shelf

import java.io.IOException
import kotlinx.coroutines.delay

// A fake source of books, from lecture 6: the books have no covers.
object FakeBookSource {

    // Waits like the network. The query "error" fails: so we can see the error screen.
    suspend fun search(query: String): List<Book> {
        delay(1500)
        if (query.trim().lowercase() == "error") {
            throw IOException("The fake source fails on the word error")
        }
        val words = query.trim().lowercase()
        if (words.isEmpty()) {
            return emptyList()
        }
        return allBooks.filter { book ->
            book.title.lowercase().contains(words) || book.author.lowercase().contains(words)
        }
    }

    // The books of a subject for Home, such as "fantasy". Waits like the network.
    suspend fun subject(name: String): List<Book> {
        delay(1500)
        val ids = if (name == "fantasy") {
            listOf("hobbit", "earthsea", "stardust", "alice", "prince", "fellowship")
        } else {
            listOf("dune", "foundation", "robot", "solaris", "odyssey", "frankenstein")
        }
        return ids.map { id -> allBooks.first { it.id == id } }
    }

    private val allBooks = listOf(
        Book("hobbit", "The Hobbit", "J. R. R. Tolkien", 1937, coverUrl = null),
        Book("fellowship", "The Fellowship of the Ring", "J. R. R. Tolkien", 1954, coverUrl = null),
        Book("towers", "The Two Towers", "J. R. R. Tolkien", 1954, coverUrl = null),
        Book("king", "The Return of the King", "J. R. R. Tolkien", 1955, coverUrl = null),
        Book("silmarillion", "The Silmarillion", "J. R. R. Tolkien", 1977, coverUrl = null),
        Book("pride", "Pride and Prejudice", "Jane Austen", 1813, coverUrl = null),
        Book("emma", "Emma", "Jane Austen", 1815, coverUrl = null),
        Book("sense", "Sense and Sensibility", "Jane Austen", 1811, coverUrl = null),
        Book("persuasion", "Persuasion", "Jane Austen", 1817, coverUrl = null),
        Book("northanger", "Northanger Abbey", "Jane Austen", 1817, coverUrl = null),
        Book("mansfield", "Mansfield Park", "Jane Austen", 1814, coverUrl = null),
        Book("earthsea", "A Wizard of Earthsea", "Ursula K. Le Guin", 1968, coverUrl = null),
        Book("lefthand", "The Left Hand of Darkness", "Ursula K. Le Guin", 1969, coverUrl = null),
        Book("dispossessed", "The Dispossessed", "Ursula K. Le Guin", 1974, coverUrl = null),
        Book("dune", "Dune", "Frank Herbert", 1965, coverUrl = null),
        Book("foundation", "Foundation", "Isaac Asimov", 1951, coverUrl = null),
        Book("robot", "I, Robot", "Isaac Asimov", 1950, coverUrl = null),
        Book("solaris", "Solaris", "Stanisław Lem", 1961, coverUrl = null),
        Book("odyssey", "2001: A Space Odyssey", "Arthur C. Clarke", 1968, coverUrl = null),
        Book("cadet", "Space Cadet", "Robert A. Heinlein", 1948, coverUrl = null),
        Book("stardust", "Stardust", "Neil Gaiman", 1999, coverUrl = null),
        Book("frankenstein", "Frankenstein", "Mary Shelley", 1818, coverUrl = null),
        Book("moby", "Moby-Dick", "Herman Melville", 1851, coverUrl = null),
        Book("alice", "Alice's Adventures in Wonderland", "Lewis Carroll", 1865, coverUrl = null),
        Book("prince", "The Little Prince", "Antoine de Saint-Exupéry", 1943, coverUrl = null),
        Book("treasure", "Treasure Island", "Robert Louis Stevenson", 1883, coverUrl = null),
        Book("jungle", "The Jungle Book", "Rudyard Kipling", 1894, coverUrl = null),
        Book("dracula", "Dracula", "Bram Stoker", 1897, coverUrl = null),
    )
}
