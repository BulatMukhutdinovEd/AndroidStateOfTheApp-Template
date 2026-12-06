// Run this file with the green arrow next to main().

import kotlin.random.Random

fun main() {
    employeeDemo()
    personDemo()
    employeeGeneratorDemo()
    totalSalary()
}

// Define a data class Employee with two properties: one for a name, and another for a salary.
// Make sure that the property for salary is mutable, otherwise you won't get a salary boost at the end of the year!
// TODO 16: declare the data class Employee here,
// then uncomment the code in employeeDemo

fun employeeDemo() {
    // val emp = Employee("Mary", 20)
    // println(emp)
    // emp.salary += 10
    // println(emp)
}

// Declare the additional data classes that are needed for this code to compile.
// TODO 17: declare the data classes Name, Address and City,
// then uncomment Person and the code in personDemo
// data class Person(val name: Name, val address: Address, val ownsAPet: Boolean = true)

fun personDemo() {
    // val person = Person(
    //     Name("John", "Smith"),
    //     Address("123 Fake Street", City("Springfield", "US")),
    //     ownsAPet = false
    // )
    // println(person)
}

// To test your code, you need a generator that can create random employees. Define a RandomEmployeeGenerator class
// with a fixed list of potential names (inside the class body). Configure the class with a minimum and maximum salary
// (inside the class header). In the class body, define the generateEmployee() function.
// TODO 18: declare the class RandomEmployeeGenerator,
// then uncomment the code in employeeGeneratorDemo

fun employeeGeneratorDemo() {
    // val empGen = RandomEmployeeGenerator(10, 30)
    // println(empGen.generateEmployee())
    // println(empGen.generateEmployee())
    // println(empGen.generateEmployee())
    // empGen.minSalary = 50
    // empGen.maxSalary = 100
    // println(empGen.generateEmployee())
}

// workerById gives you access to a database of workers of a company. It returns a value of the Worker? type,
// so the result can be null. Write salaryById: it returns the salary of the worker with this id,
// or 0 if the worker is missing from the database.
data class Worker(val name: String, var salary: Int)

fun workerById(id: Int) = when (id) {
    1 -> Worker("Mary", 20)
    2 -> null
    3 -> Worker("John", 21)
    4 -> Worker("Ann", 23)
    else -> null
}

fun salaryById(id: Int): Int = 0 // TODO 19: replace 0

fun totalSalary() {
    println((1..5).sumOf { id -> salaryById(id) })
}
