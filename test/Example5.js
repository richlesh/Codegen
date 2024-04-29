#!/usr/bin/env node;
/******************************************************************************
 * This program demonstrates output formatting using format().
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

const Utils = require('./Utils');

const main = async () => {
	const FIRST = "First";
	const MIDDLE = "Middle";
	const LASTNAME = "Last";
	const LEFT = "Left";
	const CENTER = "Center";
	const RIGHT = "Right";
	const FAVORITE = "kerfuffle";
	const i1 = 3261963;
	const i2 = -42;
	const FP1 = 3.1415926;
	const FP2 = 2.99792458e9;
	const FP3 = -1.234e-4;
	let x = 500;
	const testArray = [100, 200, 300];

	let s = Utils.format("{2}, {0} {1}", FIRST, MIDDLE, LASTNAME);
	console.log(s);
	s = Utils.format("{0} {1} {2}", LEFT, CENTER, RIGHT);
	console.log(s);
	console.log(Utils.format("Favorite number is {0}", i1));

	for (let i = 0; i <= 1500; i += 500) {
		if (i > 1000) {
			console.log([i, " Greater than 1000"].join(''));
		} else if (i > 100) {
			console.log([i, " Greater than 100 but less than or equal to 1000"].join(''));
		} else {
			console.log([i, " Less than or equal to 100"].join(''));
		}
	}

	console.log(Utils.format("Favorite FP is {0}", FP1));

	while (x < 505) {
		console.log(x);
		++x;
	}

	for (let i = 1; i < 5; ++i) {
		console.log(i);
	}

	for (let i = 5; i > 1; --i) {
		console.log(i);
	}

	for (let i = 1; i <= 5; ++i) {
		console.log(i);
	}

	for (let i = 2; i <= 8; i += 2) {
		console.log(i);
	}

	x = 10;
	do {
		console.log(x);
		x -= 2;
	} while (x > 0);

	for (let i of testArray) {
		console.log(i);
	}

	for (x = 500; x <= 506; ++x) {
		switch (x) {
			case 500:
			case 501:
			case 502:
				console.log("500 - 502");
				break;
			case 503:
				console.log(503);
				break;
			case 506:
				console.log(506);
				break;
			default:
				console.log("Default");
				break;
		}
	}

	console.log(Utils.format("Favorite s is {0:s}", FAVORITE));
	console.log(Utils.format("Favorite .2s is {0:.2s}", FAVORITE));
	console.log(Utils.format("Favorite 11s is     |{0:11s}|", FAVORITE));
	console.log(Utils.format("Favorite 11.2s is   |{0:11.2s}|", FAVORITE));
	console.log(Utils.format("Favorite 11.2s is  |{0:<11.2s}|", FAVORITE));
	console.log(Utils.format("Favorite ^11.2s is  |{0:^11.2s}|", FAVORITE));
	console.log(Utils.format("Favorite >11.2s is  |{0:>11.2s}|", FAVORITE));
	console.log(Utils.format("Favorite .11.2s is |{0:.<11.2s}|", FAVORITE));
	console.log(Utils.format("Favorite *^11.2s is |{0:*^11.2s}|", FAVORITE));
	console.log(Utils.format("Favorite ->11.2s is |{0:->11.2s}|", FAVORITE));

	console.log(Utils.format("Favorite d is {0:d}", i1));
	console.log(Utils.format("Another d is {0:d}", i2));
	console.log(Utils.format("Favorite b is {0:b}", i1));
	console.log(Utils.format("Another B is {0:b}", i2));
	console.log(Utils.format("Favorite o is {0:o}", i1));
	console.log(Utils.format("Another o is {0:o}", i2));
	console.log(Utils.format("Favorite x is {0:x}", i1));
	console.log(Utils.format("Another X is {0:X}", i2));
	console.log(Utils.format("Favorite #b is {0:#b}", i1));
	console.log(Utils.format("Another #B is {0:#b}", i2));
	console.log(Utils.format("Favorite #o is {0:#o}", i1));
	console.log(Utils.format("Another #o is {0:#o}", i2));
	console.log(Utils.format("Favorite #x is {0:#x}", i1));
	console.log(Utils.format("Another #X is {0:#X}", i2));
	console.log(Utils.format("Favorite 11d is   |{0:11d}|", i1));
	console.log(Utils.format("Favorite +11d is  |{0:+11d}|", i1));
	console.log(Utils.format("Favorite 011d is  |{0:011d}|", i1));
	console.log(Utils.format("Favorite 011x is  |{0:011x}|", i1));
	console.log(Utils.format("Favorite #011x is |{0:#011x}|", i1));

	console.log(Utils.format("Favorite f is {0:f}", FP1));
	console.log(Utils.format("Another f is {0:f}", FP2));
	console.log(Utils.format("One more f is {0:f}", FP3));
	console.log(Utils.format("Favorite e is {0:e}", FP1));
	console.log(Utils.format("Another e is {0:e}", FP2));
	console.log(Utils.format("One more e is {0:e}", FP3));
	console.log(Utils.format("Favorite g is {0:g}", FP1));
	console.log(Utils.format("Another g is {0:g}", FP2));
	console.log(Utils.format("One more g is {0:g}", FP3));
	console.log(Utils.format("Favorite .2f is {0:.2f}", FP1));
	console.log(Utils.format("Another .2f is {0:.2f}", FP2));
	console.log(Utils.format("One more .2f is {0:.2f}", FP3));
	console.log(Utils.format("Favorite .2e is {0:.2e}", FP1));
	console.log(Utils.format("Another .2e is {0:.2e}", FP2));
	console.log(Utils.format("One more .2e is {0:.2e}", FP3));
	console.log(Utils.format("Favorite .2g is {0:.2g}", FP1));
	console.log(Utils.format("Another .2g is {0:.2g}", FP2));
	console.log(Utils.format("One more .2g is {0:.2g}", FP3));
	console.log(Utils.format("Favorite 15.2f is |{0:15.2f}|", FP1));
	console.log(Utils.format("Another 15.2e is  |{0:15.2e}|", FP2));
	console.log(Utils.format("One more 15.2g is |{0:15.2g}|", FP3));
}
main().catch( e => { console.error(e) } );

