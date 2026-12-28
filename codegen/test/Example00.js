#!/usr/bin/env node;
/******************************************************************************
 * This program tests basic type declarations.
 * 
 * Copyright © 2021 Richard Lesh.  All rights reserved.
 *****************************************************************************/

const Utils = require('./Utils');

var GLOBAL_BOOL;
var GLOBAL_BYTE;
var GLOBAL_SHORT;
var GLOBAL_INT16;
var GLOBAL_INT;
var GLOBAL_INT32;
var GLOBAL_LONG;
var GLOBAL_INT64;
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
	static #count = 0;

	constructor(tempInCelsius) {
		Temperature.incrCount();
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

	static getCount() {
		return Temperature.#count;
	}

	static incrCount() {
		Temperature.#count = Temperature.#count + 1;
	}

	toString() {
		const s = ["Temperature(", String(this.#temperatureInCelsius), ")"].join('');
		return s;
	}
}

const main = async () => {
	let localBool = true;
	let localInt = 0;
	let localDouble = 1.23;
	let localString = "Hello";
	const constInt32 = 326;
	const constInt64 = 3261963;
	const constDouble = 3.1415926;
	const constString = "Goodbye";
	let boolList = [true, false];
	let intList = [1, 2, 3];
	let codepointList = [100, 200, 300];
	let stringList = ["abc", "def"];
	let intMap = new Map([
		["Hello", 326],
		["Goodbye", 623]
	]);
	const twoTuple = [326, "Chao"];
	const threeTuple = ["Hello", 3.1415, 326];
	const REGGIE = /^.*x$/gi;
	const c = Color.RED;
	let t = new Temperature(0.0);
	console.log(["Temperature Count: ", Temperature.getCount()].join(''));
	const int2dList = [];
	const mapList = [];
	const tupleList = [];
	const listMap = new Map();
	const mapMap = new Map();
	const tupleMap = new Map();
	const listTuple = [326, Utils.deepCopy(intList)];
	const mapTuple = [326, Utils.deepCopy(intMap)];
	const tupleTuple = [326, Utils.deepCopy(twoTuple)];
	const fancyTuple = [Utils.deepCopy(intList), Utils.deepCopy(stringList), Utils.deepCopy(intMap), ["Goodbye", 1963, 3.1415926]];

	console.log(["localBool: ", localBool].join(''));
	localBool = false;
	console.log(["localBool: ", localBool].join(''));
	console.log(["localInt: ", localInt].join(''));
	localInt = 0x7fffffff;
	console.log(["localInt: ", localInt].join(''));
	console.log(["localDouble: ", localDouble].join(''));
	localDouble = 4.56;
	console.log(["localDouble: ", localDouble].join(''));
	console.log(["localString: ", localString].join(''));
	localString = "Goodbye";
	console.log(["localString: ", localString].join(''));
	localInt = -0x7fffffff;
	console.log(["localInt: ", localInt].join(''));
	localInt = (0x80000000|0);
	console.log(["localInt: ", localInt].join(''));
	localInt = ~((0x80000000|0));
	console.log(["localInt: ", localInt].join(''));
	localInt = (0xffffffff|0);
	console.log(["localInt: ", localInt].join(''));
	localInt = -0x1;
	console.log(["localInt: ", localInt].join(''));

	localBool = false;
	console.log(["localBool: ", localBool].join(''));
	localDouble = 3.14;
	console.log(["localDouble: ", localDouble].join(''));
	localString = "Aloha";
	console.log(["localString: ", localString].join(''));
	console.log(["constInt32: ", constInt32].join(''));
	console.log(["constInt64: ", constInt64].join(''));
	console.log(["constDouble: ", constDouble].join(''));
	console.log(["constString: ", constString].join(''));
	console.log(["c: ", Utils.intToEnum(Color, c)].join(''));
	console.log(["reggie: ", REGGIE.toString()].join(''));
	console.log(["t: ", t.toString()].join(''));

	console.log(["boolList size: ", boolList.length].join(''));
	boolList.push(false);
	boolList.push(true);
	console.log(["boolList size: ", boolList.length].join(''));
	console.log(["boolList: ", Utils.listToString(boolList)].join(''));

	console.log(["intList size: ", intList.length].join(''));
	intList.push(4);
	intList.push(5);
	intList.push(6);
	console.log(["intList size: ", intList.length].join(''));
	console.log(["intList: ", Utils.listToString(intList)].join(''));

	console.log(["codepointList size: ", codepointList.length].join(''));
	codepointList.push("1".codePointAt(0));
	codepointList.push("2".codePointAt(0));
	codepointList.push("3".codePointAt(0));
	console.log(["codepointList size: ", codepointList.length].join(''));
	console.log(["codepointList: ", Utils.listToString(codepointList)].join(''));

	console.log(["stringList size: ", stringList.length].join(''));
	stringList.push("ghi");
	console.log(["stringList size: ", stringList.length].join(''));
	console.log(["stringList: ", Utils.listToString(stringList)].join(''));

	console.log(["intMap size: ", intMap.size].join(''));
	intMap.set("red", 1);
	intMap.set("blue", 2);
	intMap.set("blue", 3);
	console.log(["intMap size: ", intMap.size].join(''));
	console.log(["intMap: ", Utils.mapToString(intMap)].join(''));

	console.log(Utils.tupleToString(twoTuple));
	console.log(Utils.tupleToString(threeTuple));
	console.log(Utils.tupleToString(listTuple));
	console.log(Utils.tupleToString(mapTuple));
	console.log(Utils.tupleToString(tupleTuple));
	console.log(Utils.tupleToString(fancyTuple));

	console.log(Utils.listToString(int2dList));
	console.log(Utils.listToString(mapList));
	console.log(Utils.listToString(tupleList));
	console.log(Utils.mapToString(listMap));
	console.log(Utils.mapToString(mapMap));
	console.log(Utils.mapToString(tupleMap));

}
main().catch( e => { console.error(e) } );

