// "L11: Sample users" (a Run configuration in .run/, the folder Lecture 11).
// It sends the events of 8,000 made-up users of SoiBite to your project of PostHog,
// so the funnel of lecture 11 has something to count. The events are spread over the last 6 days.
// It reads your token from the file local.properties: the line posthogKey=…
// You do not need to read this file: it only makes the data.

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Instant
import java.util.Properties

// A dish of the menu for the made-up users: its id and its price in baht.
class SampleDish(val id: String, val price: Int)

// A market and how its made-up users behave.
// picks: the dishes that they open and add. A dish that they pick more often is in the list more times.
// users: how many open the menu. add: how many of them add a dish. checkout: how many open Checkout.
// purchase: how many place the order. failed: how many see "The order did not go through".
class SampleMarket(
    val name: String,
    val picks: List<SampleDish>,
    val users: Int,
    val add: Int,
    val checkout: Int,
    val purchase: Int,
    val failed: Int,
)

tasks.register("sampleUsers") {
    group = "course"
    description = "Sends the events of 8,000 made-up users of SoiBite to your project of PostHog."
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

        val padthai = SampleDish("padthai", 80)
        val krapao = SampleDish("krapao", 70)
        val somtam = SampleDish("somtam", 60)
        val satay = SampleDish("satay", 75)
        val prawn = SampleDish("prawn", 220)
        val mango = SampleDish("mango", 90)
        val milktea = SampleDish("milktea", 45)
        val markets = listOf(
            SampleMarket(
                name = "Lantern Market",
                picks = List(10) { padthai } +
                    List(8) { krapao } +
                    List(7) { somtam } +
                    List(6) { satay } +
                    List(2) { prawn } +
                    mango +
                    milktea,
                users = 5000,
                add = 1400,
                checkout = 1190,
                purchase = 1120,
                failed = 30,
            ),
            SampleMarket(
                name = "River Market",
                picks = List(3) { satay } +
                    prawn +
                    List(4) { mango } +
                    List(3) { milktea },
                users = 3000,
                add = 1650,
                checkout = 1400,
                purchase = 700,
                failed = 640,
            ),
        )

        val now = Instant.now().epochSecond
        val spreadMinutes = 6 * 24 * 60
        val events = mutableListOf<String>()
        var userNumber = 0
        var orderNumber = 100

        // One event as JSON. properties: the part inside the braces, already as JSON.
        fun event(name: String, user: String, at: Long, market: String, properties: String): String {
            val comma = if (properties.isEmpty()) "" else ","
            return """{"event":"$name","distinct_id":"$user","timestamp":"${Instant.ofEpochSecond(at)}",""" +
                """"properties":{"market":"$market","sample":true,"${'$'}process_person_profile":false$comma$properties}}"""
        }

        for (market in markets) {
            for (i in 0 until market.users) {
                userNumber++
                val user = "sample-user-$userNumber"
                // the user opens the app at some minute of the last 6 days:
                // the funnel of PostHog shows the last 7 days from the start
                var at = now - 600 - ((userNumber * 7919L) % spreadMinutes) * 60
                events += event("screen_view", user, at, market.name, """"screen_name":"Menu"""")
                // every 3rd user opens a dish
                val dish = market.picks[userNumber % market.picks.size]
                if (userNumber % 3 == 0) {
                    at += 15
                    events += event("screen_view", user, at, market.name, """"screen_name":"Dish"""")
                    events += event(
                        "view_item", user, at, market.name,
                        """"item_id":"${dish.id}","value":${dish.price},"currency":"THB"""",
                    )
                }
                if (i >= market.add) {
                    continue
                }
                // the user adds 1 or 2 dishes
                var total = 0
                val dishes = 1 + userNumber % 2
                for (n in 0 until dishes) {
                    val added = market.picks[(userNumber + n) % market.picks.size]
                    at += 20
                    total += added.price
                    events += event(
                        "add_to_cart", user, at, market.name,
                        """"item_id":"${added.id}","quantity":1,"value":${added.price},"currency":"THB"""",
                    )
                }
                at += 10
                events += event("screen_view", user, at, market.name, """"screen_name":"Cart"""")
                if (i >= market.checkout) {
                    continue
                }
                at += 15
                events += event("begin_checkout", user, at, market.name, """"value":$total,"currency":"THB"""")
                events += event("screen_view", user, at, market.name, """"screen_name":"Checkout"""")
                at += 25
                if (i < market.purchase) {
                    orderNumber++
                    events += event(
                        "purchase", user, at, market.name,
                        """"order_id":$orderNumber,"value":$total,"currency":"THB"""",
                    )
                    events += event("screen_view", user, at, market.name, """"screen_name":"Order"""")
                } else if (i < market.purchase + market.failed) {
                    events += event("order_failed", user, at, market.name, """"reason":"no_connection"""")
                }
            }
        }

        val client = HttpClient.newHttpClient()
        var sent = 0
        for (batch in events.chunked(1000)) {
            val body = """{"api_key":"$key","batch":[${batch.joinToString(",")}]}"""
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
        println("Done: the events of $userNumber made-up users are in your project. PostHog shows them in 1 or 2 minutes.")
    }
}
