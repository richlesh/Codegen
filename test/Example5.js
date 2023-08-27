#!/usr/bin/env node;
/******************************************************************************
 * This program demonstrates output formatting using format().
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

const Utils = require('./Utils');

const main = async () => {
	const first = "First";
	const middle = "Middle";
	const lastname = "Last";
	const left = "Left";
	const center = "Center";
	const right = "Right";
	const favorite = "kerfuffle";
	const i1 = 3261963;
	const i2 = -42;
	const fp1 = 3.1415926;
	const fp2 = 2.99792458e9;
	const fp3 = -1.234e-4;
	let x = 500;
	let testArray = [100, 200, 300];

	let s = Utils.format("{2}, {0} {1}", first, middle, lastname);
	console.log(s);
	s = Utils.format("{0} {1} {2}", left, center, right);
	console.log(s);
	console.log(Utils.format("Favorite number is {0}", i1));

	for (x = 0; x <= 1500; x += 500) {
		if (x > 1000) {
			console.log(String(x) + " Greater than 1000");
		} else if (x > 100) {
			console.log(String(x) + " Greater than 100 but less than or equal to 1000");
		} else {
			console.log(String(x) + " Less than or equal to 100");
		}
	}

	console.log(Utils.format("Favorite FP is {0}", fp1));

	while (x < 505) {
		console.log(String(x));
		++x;
	}

	for (let i = 1; i < 5; ++i) {
		console.log(String(i));
	}

	for (let i = 5; i > 1; --i) {
		console.log(String(i));
	}

	for (let i = 1; i <= 5; ++i) {
		console.log(String(i));
	}

	for (let i = 2; i <= 8; i += 2) {
		console.log(String(i));
	}

	x = 10;
	do {
		console.log(String(x));
		x -= 2;
	} while (x > 0);

	for (let i of testArray) {
		console.log(String(i));
	}

	for (x = 500; x <= 506; ++x) {
		switch (x) {
			case 500:
			case 501:
			case 502:
				console.log("500 - 502");
				break;
			case 503:
				console.log(String(503));
				break;
			case 506:
				console.log(String(506));
				break;
			default:
				console.log("Default");
				break;
		}
	}

	console.log(Utils.format("Favorite s is {0:s}", favorite));
	console.log(Utils.format("Favorite .2s is {0:.2s}", favorite));
	console.log(Utils.format("Favorite 11s is     |{0:11s}|", favorite));
	console.log(Utils.format("Favorite 11.2s is   |{0:11.2s}|", favorite));
	console.log(Utils.format("Favorite 11.2s is  |{0:<11.2s}|", favorite));
	console.log(Utils.format("Favorite ^11.2s is  |{0:^11.2s}|", favorite));
	console.log(Utils.format("Favorite >11.2s is  |{0:>11.2s}|", favorite));
	console.log(Utils.format("Favorite .11.2s is |{0:.<11.2s}|", favorite));
	console.log(Utils.format("Favorite *^11.2s is |{0:*^11.2s}|", favorite));
	console.log(Utils.format("Favorite ->11.2s is |{0:->11.2s}|", favorite));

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

	console.log(Utils.format("Favorite f is {0:f}", fp1));
	console.log(Utils.format("Another f is {0:f}", fp2));
	console.log(Utils.format("One more f is {0:f}", fp3));
	console.log(Utils.format("Favorite e is {0:e}", fp1));
	console.log(Utils.format("Another e is {0:e}", fp2));
	console.log(Utils.format("One more e is {0:e}", fp3));
	console.log(Utils.format("Favorite g is {0:g}", fp1));
	console.log(Utils.format("Another g is {0:g}", fp2));
	console.log(Utils.format("One more g is {0:g}", fp3));
	console.log(Utils.format("Favorite .2f is {0:.2f}", fp1));
	console.log(Utils.format("Another .2f is {0:.2f}", fp2));
	console.log(Utils.format("One more .2f is {0:.2f}", fp3));
	console.log(Utils.format("Favorite .2e is {0:.2e}", fp1));
	console.log(Utils.format("Another .2e is {0:.2e}", fp2));
	console.log(Utils.format("One more .2e is {0:.2e}", fp3));
	console.log(Utils.format("Favorite .2g is {0:.2g}", fp1));
	console.log(Utils.format("Another .2g is {0:.2g}", fp2));
	console.log(Utils.format("One more .2g is {0:.2g}", fp3));
	console.log(Utils.format("Favorite 15.2f is |{0:15.2f}|", fp1));
	console.log(Utils.format("Another 15.2e is  |{0:15.2e}|", fp2));
	console.log(Utils.format("One more 15.2g is |{0:15.2g}|", fp3));
}
main().catch( e => { console.error(e) } );
