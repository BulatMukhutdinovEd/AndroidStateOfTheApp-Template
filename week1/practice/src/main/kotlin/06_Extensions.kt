// Run this file with the green arrow next to main().

fun main() {
    positiveDemo()
    palindromeDemo()
    priceDemo()
    emailDemo()
}

// Write an extension function called isPositive that takes an integer and checks whether it is positive.
// TODO 20: write isPositive here,
// then uncomment the line in positiveDemo

fun positiveDemo() {
    // println(1.isPositive())
}

// Write an extension function called isPalindrome that checks whether a string reads the same backwards,
// like "level".
// TODO 21: write isPalindrome here,
// then uncomment the lines in palindromeDemo

fun palindromeDemo() {
    // println("level".isPalindrome())
    // println("kotlin".isPalindrome())
}

// Rewrite the getPriceInRubles function as a single-expression function
// that uses safe call operators ?. and the let scope function.
data class ProductInfo(val priceInBaht: Double?)

class Product {
    fun getProductInfo(): ProductInfo? {
        return ProductInfo(100.0)
    }
}

// TODO 22: rewrite this function
fun Product.getPriceInRubles(): Double? {
    val info = getProductInfo()
    if (info == null) return null
    val price = info.priceInBaht
    if (price == null) return null
    return convertToRubles(price)
}

fun convertToRubles(baht: Double): Double {
    return baht * 2.5
}

fun priceDemo() {
    val product = Product()
    val priceInRubles = product.getPriceInRubles()

    if (priceInRubles != null) {
        println("Price in rubles: $priceInRubles ₽")
    } else {
        println("Price information is not available.")
    }
}

// updateEmail updates the email address of a user. Use the apply scope function to update the email address,
// and then the also scope function to print a log message: Updating email for user with ID: ${it.id}
data class User(val id: Int, var email: String)

fun updateEmail(user: User, newEmail: String): User = user // TODO 23: apply, then also

fun emailDemo() {
    val user = User(1, "old_email@example.com")
    val updatedUser = updateEmail(user, "new_email@example.com")
    println("Updated User: $updatedUser")
}
