// Run this file with the green arrow next to main().

fun main() {
    smartLightDemo()
    smartHeaterDemo()
    mediaDemo()
}

// A smart home has different types of devices that all have some basic features but also unique behaviors.
// Complete the abstract class SmartDevice so that the child class SmartLight compiles.
// TODO 24: declare the abstract class SmartDevice here,
// then uncomment SmartLight and the code in smartLightDemo

// class SmartLight(name: String) : SmartDevice(name) {
//     override fun turnOn() {
//         println("$name is now ON.")
//     }
//
//     override fun turnOff() {
//         println("$name is now OFF.")
//     }
//
//     fun adjustBrightness(level: Int) {
//         println("Adjusting $name brightness to $level%.")
//     }
// }

fun smartLightDemo() {
    // val livingRoomLight = SmartLight("Living Room Light")
    // livingRoomLight.turnOn()
    // livingRoomLight.adjustBrightness(10)
    // livingRoomLight.turnOff()
}

// Create another child class called SmartHeater that inherits from SmartDevice.
// turnOn prints "$name is now heating."
// turnOff prints "$name is now off."
// setTemperature(temperature: Int) prints "$name is set to $temperature°C."
// TODO 25: declare the class SmartHeater here,
// then uncomment the code in smartHeaterDemo

fun smartHeaterDemo() {
    // val bedroomHeater = SmartHeater("Bedroom Heater")
    // bedroomHeater.turnOn()
    // bedroomHeater.setTemperature(22)
    // bedroomHeater.turnOff()
}

// Create an interface called Media with a property title and a function play().
// Then create a class Audio that implements Media:
// title in its constructor, a property singer: String,
// and play() prints "Playing audio: $title, sung by $singer"
// TODO 26: declare the interface Media and the class Audio here,
// then uncomment the code in mediaDemo

fun mediaDemo() {
    // val audio = Audio("Let It Be", "The Beatles")
    // audio.play()
}

