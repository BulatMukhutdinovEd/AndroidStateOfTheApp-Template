// Run this file with the green arrow next to main().

fun main() {
    notificationDemo()
}

// Users can turn email and SMS notifications on and off.
// getNotificationPreferences returns the notifications that are on, for a Subscriber.
data class Subscriber(val name: String?)

fun getNotificationPreferences(
    user: Any,
    emailEnabled: Boolean,
    smsEnabled: Boolean
): List<String> {
    // TODO 32: return an empty list if user is not a Subscriber,
    // use "Guest" if the name is null,
    // and list only the notifications that are on:
    // "Email Notifications enabled for $userName"
    // "SMS Notifications enabled for $userName"
    return emptyList()
}

fun notificationDemo() {
    val alice = Subscriber("Alice")
    val guest = Subscriber(null)
    println(getNotificationPreferences(alice, emailEnabled = true, smsEnabled = false))
    println(getNotificationPreferences(guest, emailEnabled = false, smsEnabled = true))
    println(getNotificationPreferences("NotAUser", emailEnabled = true, smsEnabled = true))
}
