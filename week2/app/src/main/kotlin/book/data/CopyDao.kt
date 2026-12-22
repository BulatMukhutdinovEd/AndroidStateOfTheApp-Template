package com.stateoftheapp.shelf.book.data

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

// What the app can do with the copies on the phone.
// TODO(step 1): Make CopyDao a DAO with 2 functions:
//  book(id: String) returns a Flow<BookCopy?>: the row of the table book_copy with this id.
//  suspend fun saveBook(book: BookCopy) inserts a row; when the table has a row with this id, the new row takes its place.
//  Look at: ShelfDao in ShelfDao.kt.
//  Hint: OnConflictStrategy.REPLACE puts the new row in the place of the old one.
//  Done when: the project builds.
interface CopyDao
