#!/usr/bin/env node;
/******************************************************************************
 * This program tests basic type declarations.
 * 
 * Copyright © 2021 Richard Lesh.  All rights reserved.
 *****************************************************************************/

const Utils = require('./Utils');

var GLOBAL_BOOL;
var GLOBAL_BYTE;
var GLOBAL_CHAR;
var GLOBAL_SHORT;
var GLOBAL_INT16;
var GLOBAL_INT;
var GLOBAL_INT32;
var GLOBAL_LONG;
var GLOBAL_INT64;
var GLOBAL_DOUBLE;
var GLOBAL_STRING;
var GLOBAL_GET_BYTE;
var GLOBAL_CODEPOINT;
const GLOBAL_BOOL_CONST = false;
const GLOBAL_BYTE_CONST = 0x7f;
const GLOBAL_CHAR_CONST = "a";
const GLOBAL_SHORT_CONST = 32767;
const GLOBAL_INT16_CONST = 0x7fff;
const GLOBAL_INT_CONST = 2147483647;
const GLOBAL_INT32_CONST = 0x7fffffff;
const GLOBAL_LONG_CONST = 9223372036854775807;
const GLOBAL_INT64_CONST = 0x7fffffff;
const GLOBAL_DOUBLE_CONST = 3.141593;
const GLOBAL_STRING_CONST = "Hello, World";
const GLOBAL_GET_BYTE_CONST = 65;
const GLOBAL_CODEPOINT_CONST = 65;

const Color = Object.freeze({
	RED: 0,
	GREEN: 1,
	BLUE: 2
});

const Days = Object.freeze({
	MON: 1,
	TUE: 2,
	WED: 3
});

class Temperature {
	#temperatureInCelsius;

	constructor(tempInCelsius) {
		this.#temperatureInCelsius = tempInCelsius;
	}

	getCelsius() {
		return this.#temperatureInCelsius;
	}

	getFahrenheit() {
		return this.#temperatureInCelsius * 9.0 / 5.0 + 32.0;
	}

	setCelsius(c) {
		this.#temperatureInCelsius = c;
	}

	setFahrenheit(f) {
		this.#temperatureInCelsius = (f - 32.0) * 5.0 / 9.0;
	}
}

const main = async () => {
	let localBool = true;
	let localInt;
	let localDouble = 1.23;
	let localString = "Hello";
	let localException;
	const constInt32 = 326;
	const constInt64 = 3261963;
	const constDouble = 3.1415926;
	const constString = "Goodbye";
	let boolList = [];
	let intList = [];
	let codepointList = [];
	let exceptionList = [];
	let intMap = new Map();
	let exceptionMap = new Map();
	let twoTuple;
	let threeTuple;
	let reggie = /^.*x$/gi;
	let c = Color.RED;
	let t = new Temperature(0.0);
	let int2DList = [];
	let mapList = [];
	let tupleList = [];
	let listMap = new Map();
	let mapMap = new Map();
	let tupleMap = new Map();
	let fancyTuple;

	localInt = 0x7fffffff;
	console.log("localInt: " + String(localInt));
	localInt = -0x7fffffff;
	console.log("localInt: " + String(localInt));
	localInt = (0x80000000|0);
	console.log("localInt: " + String(localInt));
	localInt = ~((0x80000000|0));
	console.log("localInt: " + String(localInt));
	localInt = (0xffffffff|0);
	console.log("localInt: " + String(localInt));
	localInt = -0x1;
	console.log("localInt: " + String(localInt));

	localBool = false;
	console.log("localBool: " + String(localBool));
	localDouble = 3.14;
	console.log("localDouble: " + String(localDouble));
	localString = "Aloha";
	console.log("localString: " + localString);
	console.log("constInt32: " + String(constInt32));
	console.log("constInt64: " + String(constInt64));
	console.log("constDouble: " + String(constDouble));
	console.log("constString: " + constString);
	console.log("boolList: " + String(boolList.length));
	console.log("intList: " + String(intList.length));
	console.log("codepointList: " + String(codepointList.length));
	console.log("exceptionList: " + String(exceptionList.length));
	console.log("intMap: " + String(intMap.size));
	console.log("exceptionMap: " + String(exceptionMap.size));
}
main().catch( e => { console.error(e) } );
