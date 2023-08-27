#!/usr/bin/env node;
/******************************************************************************
 * This program tests tuples.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

const Utils = require('./Utils');

var TwoStrings = ["Hello", "Goodbye"];
var TwoNumbers = [326, 3.14159267];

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
	let Threesome = ["Aloha", true, 123456789];
	let Foursome = [3.14, "Goodbye", false, 326];

	console.log("TwoStrings.first: " + TwoStrings[0]);
	console.log("TwoStrings.second: " + TwoStrings[1]);
	console.log("TwoNumbers.first: " + String(TwoNumbers[0]));
	console.log("TwoNumbers.second: " + String(TwoNumbers[1]));
	console.log("Threesome.first: " + Threesome[0]);
	console.log("Threesome.second: " + String(Threesome[1]));
	console.log("Threesome.third: " + String(Threesome[2]));
	console.log("Foursome.first: " + String(Foursome[0]));
	console.log("Foursome.second: " + Foursome[1]);
	console.log("Foursome.third: " + String(Foursome[2]));
	console.log("Foursome.fourth: " + String(Foursome[3]));
	console.log("TwoStrings: " + Utils.tupleToString(TwoStrings));
	console.log("TwoNumbers: " + Utils.tupleToString(TwoNumbers));
	console.log("Threesome: " + Utils.tupleToString(Threesome));
	console.log("Foursome: " + Utils.tupleToString(Foursome));

	let bubba1 = bubbaTupleFunc(5);
	console.log("bubbaTupleFunc(5): " + Utils.tupleToString(bubba1));
	console.log("bubbaPassTupleFunc(): " + String(bubbaPassTupleFunc(bubba1)));
	let bubba2 = ["PI", 3.14159267];
	let bubba3 = bubbaPassTupleFunc3(bubba2);
	console.log("bubbaPassTupleFunc3(): " + Utils.tupleToString(bubba2));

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
