package com.stateoftheapp.shelf

import java.io.IOException
import kotlinx.coroutines.delay

// A fake source of books for today: the real search of Open Library comes with the network.
object FakeBookSource {

    // Answers at once.
    fun findNow(query: String): List<Book> {
        val words = query.trim().lowercase()
        if (words.isEmpty()) {
            return emptyList()
        }
        return allBooks.filter { book ->
            book.title.lowercase().contains(words) || book.author.lowercase().contains(words)
        }
    }

    // Waits like the network. The query "error" fails: so we can see the error screen.
    suspend fun search(query: String): List<Book> {
        delay(1500)
        if (query.trim().lowercase() == "error") {
            throw IOException("The fake source fails on the word error")
        }
        return findNow(query)
    }

    private val allBooks = listOf(
        Book("hobbit", "The Hobbit", "J. R. R. Tolkien", 1937, 0xFF2F4A3A, 0xFFF3E6C4),
        Book("fellowship", "The Fellowship of the Ring", "J. R. R. Tolkien", 1954, 0xFF5A2E1E, 0xFFF2D49B),
        Book("towers", "The Two Towers", "J. R. R. Tolkien", 1954, 0xFF1E2A44, 0xFFD7DEF0),
        Book("king", "The Return of the King", "J. R. R. Tolkien", 1955, 0xFF3B3B10, 0xFFF0E27A),
        Book("silmarillion", "The Silmarillion", "J. R. R. Tolkien", 1977, 0xFF0F3B3A, 0xFFBFE8E0),
        Book("pride", "Pride and Prejudice", "Jane Austen", 1813, 0xFFF2D7CF, 0xFF6B2A1E),
        Book("emma", "Emma", "Jane Austen", 1815, 0xFF7A1F3D, 0xFFFBE3EA),
        Book("sense", "Sense and Sensibility", "Jane Austen", 1811, 0xFFE9E1C8, 0xFF3E4A2B),
        Book("persuasion", "Persuasion", "Jane Austen", 1817, 0xFF23445E, 0xFFF6E7C8),
        Book("northanger", "Northanger Abbey", "Jane Austen", 1817, 0xFF4A2D5C, 0xFFEBDDF5),
        Book("mansfield", "Mansfield Park", "Jane Austen", 1814, 0xFFC9D8C5, 0xFF2A3B26),
        Book("earthsea", "A Wizard of Earthsea", "Ursula K. Le Guin", 1968, 0xFF1F3A5F, 0xFFE8EEF8),
        Book("lefthand", "The Left Hand of Darkness", "Ursula K. Le Guin", 1969, 0xFFE6E2D6, 0xFF26323A),
        Book("dispossessed", "The Dispossessed", "Ursula K. Le Guin", 1974, 0xFF6E4A1F, 0xFFF7E2B8),
        Book("dune", "Dune", "Frank Herbert", 1965, 0xFFC8692B, 0xFFFFF1DC),
        Book("foundation", "Foundation", "Isaac Asimov", 1951, 0xFF123B5C, 0xFFBFE3FF),
        Book("robot", "I, Robot", "Isaac Asimov", 1950, 0xFF37474F, 0xFFFFD54F),
        Book("solaris", "Solaris", "Stanisław Lem", 1961, 0xFF3B1F4F, 0xFFF5D0FF),
        Book("odyssey", "2001: A Space Odyssey", "Arthur C. Clarke", 1968, 0xFF101820, 0xFFE0E6F0),
        Book("cadet", "Space Cadet", "Robert A. Heinlein", 1948, 0xFF8C2F1C, 0xFFFFE0C2),
        Book("stardust", "Stardust", "Neil Gaiman", 1999, 0xFF0E1B2C, 0xFFF2C14E),
        Book("frankenstein", "Frankenstein", "Mary Shelley", 1818, 0xFF2B2B2E, 0xFFC9E265),
        Book("moby", "Moby-Dick", "Herman Melville", 1851, 0xFF1D4E63, 0xFFE3F2F7),
        Book("alice", "Alice's Adventures in Wonderland", "Lewis Carroll", 1865, 0xFF7FB3D5, 0xFF1B2A3A),
        Book("prince", "The Little Prince", "Antoine de Saint-Exupéry", 1943, 0xFFF4D35E, 0xFF283044),
        Book("treasure", "Treasure Island", "Robert Louis Stevenson", 1883, 0xFF9C6B30, 0xFFFFF3DD),
        Book("jungle", "The Jungle Book", "Rudyard Kipling", 1894, 0xFF2E5E3A, 0xFFE6F2D8),
        Book("dracula", "Dracula", "Bram Stoker", 1897, 0xFF5B0E14, 0xFFF4D6D6),
    )
}
