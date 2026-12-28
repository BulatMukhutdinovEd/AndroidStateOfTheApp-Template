package com.stateoftheapp.soibite

import com.stateoftheapp.soibite.cart.data.CartDao
import com.stateoftheapp.soibite.cart.data.CartLine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

// The table cart_line for our tests: a list in memory, with no database and no phone.
class FakeCartDao : CartDao {

    // The rows of the table.
    private val rows = MutableStateFlow<List<CartLine>>(emptyList())

    override fun lines(): Flow<List<CartLine>> {
        // in the order in which the dishes came, as the query of the real CartDao
        return rows.map { list -> list.sortedBy { it.addedAt } }
    }

    override suspend fun line(dishId: String): CartLine? {
        return rows.value.find { it.dish.id == dishId }
    }

    override suspend fun put(line: CartLine) {
        // the row of this dish goes away, and the new row comes in its place
        rows.update { old -> old.filter { it.dish.id != line.dish.id } + line }
    }

    override suspend fun remove(dishId: String) {
        // TODO(step 3): Take the row of this dish out of the list rows.
        //  Look at: the function put above.
        //  Done when: the test theLastOneTakesTheLineOut of CartRepositoryTest is green.
    }

    override suspend fun clear() {
        rows.value = emptyList()
    }
}
