// "L12: Experiment users" (a Run configuration in .run/, the folder Lecture 12).
// It sends the events of 8,000 made-up users of SoiBite to your project of PostHog,
// so the A/B test of lecture 12 has something to count: 4,000 users with our own scanner (control)
// and 4,000 users with the scanner of Google (test). Each of them tapped Scan the code.
// First launch the experiment in PostHog, then run this: PostHog counts only what came after the launch.
// It reads your token from the file local.properties: the line posthogKey=…
// You do not need to read this file: it only makes the data.

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Instant
import java.util.Properties

// A dish of the menu for the made-up users: its id and its price in baht.
class TestDish(val id: String, val price: Int)

// A variant of the test and how its made-up users behave.
// users: how many tap Scan the code. menu: how many of them come to the menu. add: how many add a dish.
// orders: how many place an order with 1 dish, with 2 dishes and with 3 dishes.
class TestVariant(
    val name: String,
    val users: Int,
    val menu: Int,
    val add: Int,
    val orders: List<Int>,
)

tasks.register("experimentUsers") {
    group = "course"
    description = "Sends the events of 8,000 made-up users of the A/B test to your project of PostHog."
    val propertiesFile = rootDir.resolve("local.properties")
    doLast {
        val properties = Properties()
        if (propertiesFile.isFile) {
            propertiesFile.inputStream().use { properties.load(it) }
        }
        val key = properties.getProperty("posthogKey", "").trim()
        val host = properties.getProperty("posthogHost", "https://us.i.posthog.com").trim()
        if (key.isEmpty()) {
            throw GradleException("There is no token. Put it into local.properties: posthogKey=…")
        }

        val dishes = listOf(
            TestDish("padthai", 80),
            TestDish("krapao", 70),
            TestDish("somtam", 60),
            TestDish("satay", 75),
            TestDish("mango", 90),
            TestDish("milktea", 45),
        )
        val variants = listOf(
            TestVariant(name = "control", users = 4000, menu = 3100, add = 2050, orders = listOf(1000, 508, 172)),
            TestVariant(name = "test", users = 4000, menu = 3500, add = 2250, orders = listOf(1110, 552, 178)),
        )

        // PostHog counts only the events after the launch of the experiment, so all of them happen now
        val now = Instant.now()
        val events = mutableListOf<String>()
        var userNumber = 0
        var orderNumber = 1000

        // One event as JSON. second: how many seconds after now. properties: the part inside the braces, as JSON.
        fun event(name: String, user: String, second: Long, properties: String): String {
            return """{"event":"$name","distinct_id":"$user","timestamp":"${now.plusSeconds(second)}",""" +
                """"properties":{"market":"Lantern Market","sample":true,""" +
                """"${'$'}process_person_profile":false,$properties}}"""
        }

        for (variant in variants) {
            // how many dishes each order has: 1, 1, …, 2, 2, …, 3, 3, …
            val sizes = variant.orders.flatMapIndexed { index, count -> List(count) { index + 1 } }
            for (i in 0 until variant.users) {
                userNumber++
                val user = "sample-scan-user-$userNumber"
                // he taps Scan the code, and the app reads the flag: from now on this user is in the test
                events += event(
                    "${'$'}feature_flag_called", user, 0,
                    """"${'$'}feature_flag":"scanner","${'$'}feature_flag_response":"${variant.name}"""",
                )
                if (i >= variant.menu) {
                    continue
                }
                events += event("screen_view", user, 1, """"screen_name":"Menu"""")
                if (i >= variant.add) {
                    continue
                }
                val size = if (i < sizes.size) sizes[i] else 1
                var total = 0
                for (n in 0 until size) {
                    val dish = dishes[(userNumber + n) % dishes.size]
                    total += dish.price
                    events += event(
                        "add_to_cart", user, 2,
                        """"item_id":"${dish.id}","quantity":1,"value":${dish.price},"currency":"THB"""",
                    )
                }
                events += event("screen_view", user, 3, """"screen_name":"Cart"""")
                if (i >= sizes.size) {
                    continue
                }
                orderNumber++
                events += event("begin_checkout", user, 4, """"value":$total,"currency":"THB"""")
                events += event("screen_view", user, 4, """"screen_name":"Checkout"""")
                events += event(
                    "purchase", user, 5,
                    """"order_id":$orderNumber,"value":$total,"currency":"THB"""",
                )
                events += event("screen_view", user, 5, """"screen_name":"Order"""")
            }
        }

        val client = HttpClient.newHttpClient()
        var sent = 0
        for (batch in events.chunked(1000)) {
            // sent_at: PostHog corrects the time of the events when the clock of this computer is wrong
            val body = """{"api_key":"$key","sent_at":"${Instant.now()}","batch":[${batch.joinToString(",")}]}"""
            val request = HttpRequest.newBuilder(URI.create("$host/batch/"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build()
            val response = client.send(request, HttpResponse.BodyHandlers.ofString())
            if (response.statusCode() != 200) {
                throw GradleException(
                    "PostHog did not take the events: ${response.statusCode()} ${response.body()}\n" +
                        "Check the token in local.properties and the internet connection."
                )
            }
            sent += batch.size
            println("Sent $sent of ${events.size} events")
        }
        println("Done: the events of $userNumber made-up users are in your project. PostHog shows them in a few minutes.")
    }
}
