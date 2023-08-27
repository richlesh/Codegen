#!/usr/bin/env node;
/******************************************************************************
 * This program tests basic type declarations.
 * 
 * Copyright © 2021 Richard Lesh.  All rights reserved.
 *****************************************************************************/

const Utils = require('./Utils');

var globalBool;
var globalByte;
var globalChar;
var globalShort;
var globalInt16;
var globalInt;
var globalInt32;
var globalLong;
var globalInt64;
var globalDouble;
var globalString;
var globalGetByte_T;
var globalCodePoint_T;
const globalBoolConst = false;
const globalByteConst = 0x7f;
const globalCharConst = "a";
const globalShortConst = 32767;
const globalInt16Const = 0x7fff;
const globalIntConst = 2147483647;
const globalInt32Const = 0x7fffffff;
const globalLongConst = 9223372036854775807;
const globalInt64Const = 0x7fffffff;
const globalDoubleConst = 3.141593;
const globalStringConst = "Hello, World";
const globalGetByte_TConst = 65;
const globalCodePoint_TConst = 65;

const Color = Object.freeze({
	red: 0,
	green: 1,
	blue: 2
});

class Temperature {
	#temperatureInCelsius = 0.0;

	constructor(tempInCelsius) {
		this.#temperatureInCelsius = tempInCelsius;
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
	let c = Color.red;
	let t = new Temperature(0.);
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

	console.log("localBool: " + String(localBool));
	console.log("localDouble: " + String(localDouble));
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
