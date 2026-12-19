package com.stateoftheapp.shelf

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.PrimaryKey
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

// What the app can do with the table book.
// TODO(step 2): Make ShelfDao a DAO with 3 functions:
//  books() returns a Flow<List<ShelfBook>>: all the rows of the table book, the newest first:
//  ordered by addedAt, from the biggest to the smallest.
//  add(book: ShelfBook) inserts a row; when the table has a row with this id, it does nothing.
//  remove(id: String) deletes the row with this id.
//  Look at: SongDao at the end of this file.
//  Done when: the project builds.
interface ShelfDao

// A sample for step 2: a table of songs and its DAO. The app does not use them.
@Entity(tableName = "song")
data class Song(
    @PrimaryKey val id: Int,
    val title: String,
    val artist: String,
)

@Dao
interface SongDao {

    // A read: SELECT. It returns a flow: the flow emits a new list after each change of the table.
    // DESC: from the biggest to the smallest, so the song with the biggest id is the 1st.
    @Query("SELECT * FROM song ORDER BY id DESC")
    fun songs(): Flow<List<Song>>

    // A new row. IGNORE: when the table has a row with this primary key, do nothing.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun add(song: Song)

    // A change of the table. :artist is the parameter artist of the function.
    @Query("DELETE FROM song WHERE artist = :artist")
    suspend fun removeAll(artist: String)
}
