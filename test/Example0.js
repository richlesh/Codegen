#!/usr/bin/env node;
/******************************************************************************
 * This program tests basic language features.
 * 
 * Supply a command line argument of "assertion", "invariant", "precondition"
 * or "postcondition" to test assertions with messages.  Use "assert" to test
 * assertion without message.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

const Utils = require('./Utils');
const assert = require('assert');

const global_bool_const_k = true;
const global_byte_const_k = 0x7f;
const global_char_const_k = "a";
const global_short_const_k = 32767;
const global_int16_const_k = 0x7fff;
const global_int_const_k = 2147483647;
const global_int32_const_k = 0x7fffffff;
const global_long_const_k = 9223372036854775807;
const global_int64_const_k = 0x7fffffff;
const global_double_const_k = 3.141593;
const global_string_const_k = "Hello, World!";
const global_getbyte_t_const_k = 65;
const global_codepoint_t_const_k = 65536;

function bubbaFunc(a, b, c, d) {
	return a + b + String(c) + String(d);
}

function thrower1() {
	throw new Utils.NumberFormatError("Test Throw 1");
}

function thrower2() {
	throw new Utils.RuntimeError("Test Throw 2");
}

// One line comment
const main = async () => {
	console.log("Debug Test");
	Utils.debug(global_bool_const_k, "Should see this debug statement.");
	Utils.debug(!global_bool_const_k, "Should not see this debug statement.");
	Utils.debug(true, "Should see this debug statement also.");
	Utils.debug(true, String(123) + String(456) + String(768) + " Concat debug.");

	console.log("UseUnicode Test");
	console.log("Unicode");

	console.log("Utils Test");
	console.log("Utils");

	console.log("Language Pragma eq Test");
	const sourceLang = "Source Language: ";
	console.log(sourceLang + "js");

	console.log("Language Pragma Regex Test");
	console.log(sourceLang + "js or pl");

	console.log("UseCmdArgs Integer Test");
	console.log("UseCmdArgs == 1");

	console.log("UseCmdArgs Test");
	console.log("Program: " + Utils.filename(process.argv[1]));
	console.log("ARGC: " + String((process.argv.length - 2)));

	if (process.argv.length >= 3) {
		console.log("Command Arg 1: " + process.argv[2]);
		assert(process.argv[2] !== "assertion", "Assertion bummer");
		assert(process.argv[2] !== "invariant", "Invariant bummer");
		assert(process.argv[2] !== "precondition", "Precondition bummer");
		assert(process.argv[2] !== "postcondition", "Postcondition bummer");
		assert(process.argv[2] !== "assert", "process.argv[2] !== \"assert\"");
	}

	if (process.argv.length >= 4) {
		console.log("Command Arg 2: " + process.argv[3]);
	}

	let a = "C-3PO";
	let b = 32;
	let c = 3.1415;
	let d = true;
	let e = "e";

	console.log(String(global_bool_const_k));
	console.log(String(global_byte_const_k));
	console.log(String(global_char_const_k));
	console.log(String(global_short_const_k));
	console.log(String(global_int16_const_k));
	console.log(String(global_int_const_k));
	console.log(String(global_int32_const_k));
	console.log(String(global_long_const_k));
	console.log(String(global_int64_const_k));
	console.log(String(global_double_const_k));
	console.log(global_string_const_k);
	console.log(String(global_getbyte_t_const_k));
	console.log(String(global_codepoint_t_const_k));

	console.log(a);
	console.log(String(b));
	console.log(String(c));
	console.log(String(d));
	console.log(String(e));

	a = "Goodbye";
	b = 128;
	c = 1.23;
	d = false;
	e = "f";

	console.log(a);
	console.log(String(b));
	console.log(String(c));
	console.log(String(d));
	console.log(String(e));

	process.stdout.write("Hello, world " + a);
	process.stdout.write(String("-"));
	console.log(String(b));
	b = 326;
	console.log("Hello, world " + a + String("-") + String(b));
	console.log("Hello, \u0052\u00ed\u00E7\u0125 \u263A😎 \ud83d\ude48\ud83d\ude49\ud83d\ude4a");
	process.stdout.write(String("\"") + String("\t") + String("'") + String("\n"));
	process.stdout.write("'\t\"\t$fred[$x]\t@barney\t$wilma{$x}\t%betty\n");

	const four = 4;
	b = 2 + Math.pow(b, 3) * four;
	console.log(String(b));
	assert(b === 138583906, "b === 138583906");
	console.log(String(Math.pow(2, 50)));
	assert(Math.pow(2, 50) === 1125899906842624, "Math.pow(2, 50) === 1125899906842624");
	c = Math.pow((2.0 / 5.0), 4.0);
	console.log(String(Math.trunc(c * 10000.0)));
	assert(Math.trunc(c * 10000.0) === 256, "Math.trunc(c * 10000.0) === 256");
	d = a === "C-3PO" ? false : true;
	assert(d, "d");
	a = a + " R2-D2 " + String(42);
	console.log(a);
	assert(a === "Goodbye R2-D2 42", "a === \"Goodbye R2-D2 42\"");
	d = a === "R2-D2" ? true : false;
	assert(!d, "!d");
	d = !d;
	assert(d, "d");
	console.log("b: " + String(b) + " = 0x" + Utils.toHex(b));
	b = ~b;
	console.log("~b: " + String(b) + " = 0x" + Utils.toHex(b));
	assert(b === -138583907, "b === -138583907");
	b = ~b;
	console.log("~~b: " + String(b) + " = 0x" + Utils.toHex(b));
	assert(b === 138583906, "b === 138583906");
	b = -b;
	c = -c;
	assert(Math.trunc(c * 10000.0) === -256, "Math.trunc(c * 10000.0) === -256");
	assert(!(b > 16), "!(b > 16)");
	assert(b < 16, "b < 16");
	assert(!(b >= 16), "!(b >= 16)");
	assert(b <= 16, "b <= 16");
	assert(!(b === 16), "!(b === 16)");
	assert(b !== 16, "b !== 16");
	assert(!(a > "abc"), "!(a > \"abc\")");
	assert(a < "abc", "a < \"abc\"");
	assert(!(a >= "abc"), "!(a >= \"abc\")");
	assert(a <= "abc", "a <= \"abc\"");
	assert(!(a === "abc"), "!(a === \"abc\")");
	assert((a !== "abc"), "(a !== \"abc\")");
	assert(e < "g", "e < \"g\"");
	assert("h" > e, "\"h\" > e");
	assert(e === "f", "e === \"f\"");

	console.log("Test Hex Constants");
	b = 0x12345678;
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === 305419896, "b === 305419896");
	b = -(0x12345678);
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === -305419896, "b === -305419896");
	b = (0xFEDCBA98|0);
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === -19088744, "b === -19088744");
	b = -((0xFEDCBA98|0));
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === 19088744, "b === 19088744");
	b = 0xFFFFFFF;
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === 268435455, "b === 268435455");
	b = -(0xFFFFFFF);
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === -268435455, "b === -268435455");
	b = (0x80000000|0);
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === -2147483648, "b === -2147483648");
	b = (0xFFFFFFFF|0);
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === -1, "b === -1");
	b = -((0xFFFFFFFF|0));
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === 1, "b === 1");

	console.log("Test Bit Shift Operators");
	const INITIAL = 0x12345678;
	b = INITIAL;
	console.log("Initial: " + String(b) + " = 0x" + Utils.toHex(b));
	b = (b << 4)|0;
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === 591751040, "b === 591751040");
	b = INITIAL;
	b = (b >> 4)|0;
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === 19088743, "b === 19088743");
	b = INITIAL;
	b = (b >>> 4)|0;
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === 19088743, "b === 19088743");

	b = -INITIAL;
	console.log("Initial: " + String(b) + " = 0x" + Utils.toHex(b));
	b = (b << 4)|0;
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === -591751040, "b === -591751040");
	b = -INITIAL;
	b = (b >> 4)|0;
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === -19088744, "b === -19088744");
	b = -INITIAL;
	b = (b >>> 4)|0;
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === 249346712, "b === 249346712");

	b = 0xA123456;
	console.log("Initial: " + String(b) + " = 0x" + Utils.toHex(b));
	b = (b << 4)|0;
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === -1591524000, "b === -1591524000");
	b = 0xA123456;
	b = (b >> 4)|0;
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === 10560325, "b === 10560325");
	b = 0xA123456;
	b = (b >>> 4)|0;
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === 10560325, "b === 10560325");

	console.log("Test Bit Shift Assignment Operators");
	b = INITIAL;
	console.log("Initial: " + String(b) + " = 0x" + Utils.toHex(b));
	b <<= 4;
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === 0x23456780, "b === 0x23456780");
	b = INITIAL;
	b >>= 4;
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === 0x01234567, "b === 0x01234567");
	b = INITIAL;
	b >>>= 4;
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === 0x01234567, "b === 0x01234567");

	b = -INITIAL;
	console.log("Initial: " + String(b) + " = 0x" + Utils.toHex(b));
	b <<= 4;
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === (0xDCBA9880|0), "b === (0xDCBA9880|0)");
	b = -INITIAL;
	b >>= 4;
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === -19088744, "b === -19088744");
	b = -INITIAL;
	b >>>= 4;
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === 0xEDCBA98, "b === 0xEDCBA98");

	console.log("Bitwise AND");
	b = INITIAL;
	b = b & (0xAAAA5555|0);
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === 35673168, "b === 35673168");
	console.log("Bitwise OR");
	b = INITIAL;
	b = b | (0xAAAA5555|0);
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === (0xBABE577D|0), "b === (0xBABE577D|0)");
	console.log("Bitwise XOR");
	b = INITIAL;
	b = b ^ (0xAAAA5555|0);
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === (0xB89E032D|0), "b === (0xB89E032D|0)");
	b = -1431677611 ^ (0xAAAA5555|0);
	console.log(String(b) + " = 0x" + Utils.toHex(b));
	assert(b === 0, "b === 0");

	console.log("Arithmetic and Logic Test");
	b = 16846864;
	console.log("b: " + String(b));
	console.log("c: " + String(c));
	console.log("d: " + String(d));
	d = c > 3.0 && b > 16;
	console.log(String(d));
	assert(!d, "!d");
	d = c > 3.0 || b > 16;
	console.log(String(d));
	assert(d, "d");
	console.log(String(3.0 + Math.trunc(7.0 / 5.0)));
	assert(3.0 + Math.trunc(7.0 / 5.0) === 4.0, "3.0 + Math.trunc(7.0 / 5.0) === 4.0");
	console.log(String(3.0 + Math.trunc(b / 5)));
	assert(3.0 + Math.trunc(b / 5) === 3369375.0, "3.0 + Math.trunc(b / 5) === 3369375.0");
	console.log(String(2 / 5));
	assert(2 / 5 === 0.4, "2 / 5 === 0.4");
	console.log(String(b / 32));
	assert(b / 32 === 526464.5, "b / 32 === 526464.5");
	console.log(String(Math.trunc(c / 0.0001)));
	assert(Math.trunc(c / 0.0001) === -256, "Math.trunc(c / 0.0001) === -256");
	console.log(String(Math.trunc(1.0 / c * 10000.0 - 0.5)));
	assert(Math.trunc(1.0 / c * 10000.0 - 0.5) === -390625, "Math.trunc(1.0 / c * 10000.0 - 0.5) === -390625");

	console.log("If Statement Test");
	b = 42;
	let result;
	if (b > 10) {
		result = 1;
	} else if (b > 0) {
		result = 2;
	} else if (b > -10) {
		result = 3;
	} else {
		result = 4;
	}
	console.log(String(result));
	assert(result === 1, "result === 1");

	b = 5;
	if (b > 10) {
		result = 1;
	} else if (b > 0) {
		result = 2;
	} else if (b > -10) {
		result = 3;
	} else {
		result = 4;
	}
	console.log(String(result));
	assert(result === 2, "result === 2");

	b = -5;
	if (b > 10) {
		result = 1;
	} else if (b > 0) {
		result = 2;
	} else if (b > -10) {
		result = 3;
	} else {
		result = 4;
	}
	console.log(String(result));
	assert(result === 3, "result === 3");

	b = -15;
	if (b > 10) {
		result = 1;
	} else if (b > 0) {
		result = 2;
	} else if (b > -10) {
		result = 3;
	} else {
		result = 4;
	}
	console.log(String(result));
	assert(result === 4, "result === 4");

	result = 0;
	c = 0.0;
	d = false;
	if (c >= 0.0) {
		result = 1;
		if (d) {
			++result;
		}
	} else {
		result = -1;
	}
	console.log(String(result));
	assert(result === 1, "result === 1");

	result = 0;
	c = 0.0;
	d = true;
	if (c >= 0.0) {
		result = 1;
		if (d) {
			++result;
		}
	} else {
		result = -1;
	}
	console.log(String(result));
	assert(result === 2, "result === 2");

	result = 0;
	c = -1.0;
	d = false;
	if (c >= 0.0) {
		result = 1;
		if (d) {
			++result;
		}
	} else {
		result = -1;
	}
	console.log(String(result));
	assert(result === -1, "result === -1");

	console.log("While Statement Test");
	b = 0;
	while (b < 10) {
		console.log(String(b));
		if (b % 2 === 1) {
			console.log("odd");
		}
		++b;
	}
	assert(b === 10, "b === 10");

	do {
		console.log(String(b));
		--b;
	} while (b > 0);
	assert(b === 0, "b === 0");

	console.log("For Statement Test");
	let lastValue = 0;
	for (b = 1; b <= 5; ++b) {
		console.log(String(b));
		lastValue = b;
	}
	assert(lastValue === 5, "lastValue === 5");

	lastValue = 0;
	for (b = 1; b < 5; ++b) {
		console.log(String(b));
		lastValue = b;
	}
	assert(lastValue === 4, "lastValue === 4");

	for (let i = 5; i >= 1; --i) {
		console.log(String(i));
		lastValue = i;
	}
	assert(lastValue === 1, "lastValue === 1");

	for (let i = 5; i > 1; --i) {
		console.log(String(i));
		lastValue = i;
	}
	assert(lastValue === 2, "lastValue === 2");

	for (let i = 1; i <= 5; i += 2) {
		console.log(String(i));
		lastValue = i;
	}
	assert(lastValue === 5, "lastValue === 5");

	for (let i = 1; i < 9; i += 2) {
		console.log(String(i));
		lastValue = i;
	}
	assert(lastValue === 7, "lastValue === 7");

	let lastDouble = 0.0;
	for (c = 1.0; c < 5.0; ++c) {
		console.log(String(c));
		lastDouble = c;
	}
	assert(lastDouble === 4.0, "lastDouble === 4.0");

	for (c = 1.0; c < 7.0; c += 2.0) {
		console.log(String(c));
		lastDouble = c;
	}
	assert(lastDouble === 5.0, "lastDouble === 5.0");

	for (let x = 5.0; x > 2.0; x -= 1.0) {
		console.log(String(x));
		lastDouble = x;
	}
	assert(lastDouble === 3.0, "lastDouble === 3.0");

	for (let x = 5.0; x > 0.0; x -= 2.0) {
		console.log(String(x));
		lastDouble = x;
	}
	assert(lastDouble === 1.0, "lastDouble === 1.0");

	console.log("Old-Style For Statement Test");
	for (let b3 = 0; b3 < 10; ++b3) {
		if (b3 % 2 !== 1) {
			console.log(String(b3));
			lastValue = b3;
		}
	}
	assert(lastValue === 8, "lastValue === 8");

	for (let i = 0; i < 7; i += 2) {
		if (i === 3) {
			break;
		}
		if (i === 4) {
			break;
		}
		console.log(String(i));
		lastValue = i;
	}
	assert(lastValue === 2, "lastValue === 2");

	console.log("ForEach Statement Test");
	let loopStr = "Hello";
	let lastChar = " ";
	for (let ch of loopStr) {
		console.log(String(ch));
		lastChar = ch;
	}
	console.log("lastChar: " + String(lastChar));
	assert(lastChar === "o", "lastChar === \"o\"");

	loopStr = "Hello, world! 🥰🇺🇸";
	for (let ch of loopStr) {
		console.log(String(ch));
	}

	for (let ch of loopStr) {
		console.log(String(ch));
	}

	console.log("Test Result: Hello, \u0052\u00ed\u00E7\u01253.141593326");
	a = "Hello, ";
	console.log(bubbaFunc(a, "\u0052\u00ed\u00E7\u0125", global_double_const_k, 326));

	console.log("Test Result: Same as above but one letter per row.");
	loopStr = bubbaFunc(a, "\u0052\u00ed\u00E7\u0125", global_double_const_k, 326);
	for (let ch of loopStr) {
		console.log(String(ch));
	}

	console.log("Test Result: Alphabet one letter per row.");
	for (let ch of "abcdefghijklmnopqrstuvwxyz") {
		console.log(String(ch));
	}

	console.log("Switch Statement Test");
	let f;
	f = 1;
	switch (f) {
		case 1:
			result = 1;
			break;
		case 2:
		case 3:
			result = 2;
			break;
		case 4:
		case 5:
		case 6:
			result = 4;
			break;
		default:
			result = 0;
			break;
	}
	console.log(String(result));
	assert(result === 1, "result === 1");

	f = 2;
	switch (f) {
		case 1:
			result = 1;
			break;
		case 2:
		case 3:
			result = 2;
			break;
		case 4:
		case 5:
		case 6:
			result = 4;
			break;
		default:
			result = 0;
			break;
	}
	console.log(String(result));
	assert(result === 2, "result === 2");

	f = 3;
	switch (f) {
		case 1:
			result = 1;
			break;
		case 2:
		case 3:
			result = 2;
			break;
		case 4:
		case 5:
		case 6:
			result = 4;
			break;
		default:
			result = 0;
			break;
	}
	console.log(String(result));
	assert(result === 2, "result === 2");

	f = 4;
	switch (f) {
		case 1:
			result = 1;
			break;
		case 2:
		case 3:
			result = 2;
			break;
		case 4:
		case 5:
		case 6:
			result = 4;
			break;
		default:
			result = 0;
			break;
	}
	console.log(String(result));
	assert(result === 4, "result === 4");

	f = 5;
	switch (f) {
		case 1:
			result = 1;
			break;
		case 2:
		case 3:
			result = 2;
			break;
		case 4:
		case 5:
		case 6:
			result = 4;
			break;
		default:
			result = 0;
			break;
	}
	console.log(String(result));
	assert(result === 4, "result === 4");

	f = 6;
	switch (f) {
		case 1:
			result = 1;
			break;
		case 2:
		case 3:
			result = 2;
			break;
		case 4:
		case 5:
		case 6:
			result = 4;
			break;
		default:
			result = 0;
			break;
	}
	console.log(String(result));
	assert(result === 4, "result === 4");

	f = 7;
	switch (f) {
		case 1:
			result = 1;
			break;
		case 2:
		case 3:
			result = 2;
			break;
		case 4:
		case 5:
		case 6:
			result = 4;
			break;
		default:
			result = 0;
			break;
	}
	console.log(String(result));
	assert(result === 0, "result === 0");

	let ch = "b";
	switch (ch) {
		case "a":
			result = 1;
			break;
		case "b":
		case "c":
			result = 2;
			break;
		case "d":
		case "e":
		case "f":
			result = 4;
			break;
		default:
			result = 0;
			break;
	}
	console.log(String(result));
	assert(result === 2, "result === 2");

	ch = "f";
	switch (ch) {
		case "a":
			result = 1;
			break;
		case "b":
		case "c":
			result = 2;
			break;
		case "d":
		case "e":
		case "f":
			result = 4;
			break;
		default:
			result = 0;
			break;
	}
	console.log(String(result));
	assert(result === 4, "result === 4");

	const s = "bubba";
	switch (s) {
		case "not bubba":
			result = 1;
			break;
		case "mamma":
		case "daddy":
			result = 2;
			break;
		case "bro":
		case "sis":
		case "bubba":
			result = 3;
			break;
		default:
			result = 0;
			break;
	}
	console.log(String(result));
	assert(result === 3, "result === 3");

	console.log("Passthrough Statement Test");
	console.log("Passthrough code");

	console.log("Exec Expression Test");
	let execValue = Utils.exec("date -u");
	console.log("Date: " + execValue);
	execValue = Utils.exec("bash test.sh");
	console.log("Source Files: " + execValue);

	try {
		console.log("Try 1");
		thrower1();
	} catch (ex) {
		if (ex instanceof Utils.NumberFormatError) {
			console.log("Caught " + String(ex));
		} else if (ex instanceof Error) {
			console.log("CatchAll" + String(ex));
		}
	}
	console.log("End Try 1");

	try {
		console.log("Try 2");
		thrower2();
	} catch (ex) {
		if (ex instanceof Utils.NumberFormatError) {
			console.log("Caught " + String(ex));
		} else if (ex instanceof Error) {
			console.log("CatchAll " + String(ex));
		}
	}
	console.log("End Try 2");

	try {
		console.log("Try 3");
		thrower2();
	} catch (ex) {
		if (ex instanceof Utils.NumberFormatError) {
			console.log("Caught " + String(ex));
		} else if (ex instanceof Error) {
			console.log("Catch...");
		}
	} finally {
		console.log("This is not universally supported.");
	}
	console.log("End Try 3");

}
main().catch( e => { console.error(e) } );
