package com.stateoftheapp.tripsplit

// TODO(step 6): split total into parts that add up to total
//  exactly. The first parts get what is left: ฿10.00 among 3
//  gives ฿3.34, ฿3.33, ฿3.33. A refund (a negative total)
//  works the same way. parts must be at least 1.
//  Hint: require(parts >= 1) stops a call with 0 parts;
//  List(n) { i -> … } makes a list of n values from i;
//  % gives the rest of a division.
//  Done when: SplitTest is green, and Save no longer stops
//  the app.
fun splitEqually(total: Money, parts: Int): List<Money> = TODO("step 6")
