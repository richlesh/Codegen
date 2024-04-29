#!/usr/bin/env node;
/******************************************************************************
 * This program tests tuples.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

const Utils = require('./Utils');

const TWO_STRINGS = ["Hello", "Goodbye"];
const TWO_NUMBERS = [326, 3.14159267];

function bubbaTupleFunc(x) {
	const t = [x, x * x, x * x * x];
	return t;
}

function bubbaPassTupleFunc(t) {
	return t[0] * t[1] * t[2];
}

function bubbaPassTupleFunc3(t) {
	const newT = [t[1], t[0]];
	return newT;
}

// This is main

const main = async () => {
	let threesome = ["Aloha", true, 123456789];
	let foursome = [3.14, "Goodbye", false, 326];

	console.log(["TwoStrings.first: ", TWO_STRINGS[0]].join(''));
	console.log(["TwoStrings.second: ", TWO_STRINGS[1]].join(''));
	console.log(["TwoNumbers.first: ", TWO_NUMBERS[0]].join(''));
	console.log(["TwoNumbers.second: ", TWO_NUMBERS[1]].join(''));
	console.log(["Threesome.first: ", threesome[0]].join(''));
	console.log(["Threesome.second: ", threesome[1]].join(''));
	console.log(["Threesome.third: ", threesome[2]].join(''));
	console.log(["Foursome.first: ", foursome[0]].join(''));
	console.log(["Foursome.second: ", foursome[1]].join(''));
	console.log(["Foursome.third: ", foursome[2]].join(''));
	console.log(["Foursome.fourth: ", foursome[3]].join(''));
	console.log(["TwoStrings: ", Utils.tupleToString(TWO_STRINGS)].join(''));
	console.log(["TwoNumbers: ", Utils.tupleToString(TWO_NUMBERS)].join(''));
	console.log(["Threesome: ", Utils.tupleToString(threesome)].join(''));
	console.log(["Foursome: ", Utils.tupleToString(foursome)].join(''));

	let bubba1 = bubbaTupleFunc(5);
	console.log(["bubbaTupleFunc(5): ", Utils.tupleToString(bubba1)].join(''));
	console.log(["bubbaPassTupleFunc(): ", bubbaPassTupleFunc(bubba1)].join(''));
	let bubba2 = ["PI", 3.14159267];
	let bubba3 = bubbaPassTupleFunc3(bubba2);
	console.log(["bubbaPassTupleFunc3(): ", Utils.tupleToString(bubba2)].join(''));

	let a, b, c;
	let obilisk;
	obilisk = [1, 4, 9];
	[a, b, c] = obilisk;
	console.log(Utils.simpleMessageFormat("{0}, {1}, {2}", a, b, c));
	let d = 1, e = 2, f = 3;
	[d, e, f] = [3, 4, 5];
	console.log(Utils.simpleMessageFormat("{0}, {1}, {2}", d, e, f));
	let g = 1, h, i = 3;
	[g, h, i] = [6, 7, 8];
	console.log(Utils.simpleMessageFormat("{0}, {1}, {2}", g, h, i));
	let j, k = 1, l;
	[j, k, l] = [9, 10, 11];
	console.log(Utils.simpleMessageFormat("{0}, {1}, {2}", j, k, l));
}
main().catch( e => { console.error(e) } );

