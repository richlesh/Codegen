#!/usr/bin/env node;
/******************************************************************************
 * This program tests maps.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

const Utils = require('./Utils');

var globalStringMap = new Map([
	["first", "ABC"],
	["second", "DEF"],
	["third", "GHI"]
]);
const constGlobalInt32Map = new Map([
	[1, "first"],
	[2, "second"],
	[3, "third"]
]);
var globalBoolMap = new Map([
	["true", true],
	["false", false]
]);
const constGlobalInt64Map = new Map([
	["small", 1111],
	["medium", 22222222],
	["large", 333333333333]
]);
const constGlobalDoubleMap = new Map([
	["pi", 3.1415926535],
	["e", 2.7182818284],
	["root2", 1.4142135623],
	["phi", 1.6180339887],
	["ln2", 0.6931471805]
]);

function bubbaMapFunc(x) {
	let map = new Map();
	let s = "X";
	for (let i = 1; i <= x; ++i) {
		map.set(i, s);
		s += "X";
	}
	return map;
}

function bubbaPassMapFunc(map) {
	return map.size;
}

function bubbaPassMapFunc2(map) {
	for (let s of map.keys()) {
		map.set(s, map.get(s) * 2);
	}
	return map;
}

function bubbaPassMapFunc3(map) {
	let newMap = new Map();
	for (let s of map.keys()) {
		newMap.set(s, map.get(s) * 3);
	}
	return newMap;
}

// This is main

const main = async () => {
	let intMap = new Map();
	let doubleMap = new Map([
		["threepointone", 3.1],
		["threepointtwo", 3.2],
		["threepointthree", 3.3]
	]);
	const constInt64Map = new Map([
		["ten", 10],
		["twenty", 20],
		["thirty", 30]
	]);
	let int32Map = new Map([
		[10, "ten"],
		[9, "nine"],
		[8, "eight"]
	]);
	let int16Map = new Map([
		["one", 1],
		["two", 2],
		["three", 3]
	]);

	let keys = Array.from(globalStringMap.keys());
	console.log("globalStringMap size: " + String(keys.length));
	console.log("globalStringMap keys: " + Utils.listToString(keys));
	for (let x of globalStringMap.keys()) {
		console.log(x + " => " + globalStringMap.get(x));
	}
	console.log();

	let keys2 = Array.from(constGlobalInt32Map.keys());
	console.log("constGlobalInt32Map size: " + String(constGlobalInt32Map.size));
	console.log("constGlobalInt32Map key size: " + String(keys2.length));
	console.log("constGlobalInt32Map keys: " + Utils.listToString(keys2));
	for (let x of constGlobalInt32Map.keys()) {
		console.log(String(x) + " => " + constGlobalInt32Map.get(x));
	}
	console.log();

	console.log("globalBoolMap size: " + String(globalBoolMap.size));
	for (let x of globalBoolMap.keys()) {
		console.log(x + " => " + String(globalBoolMap.get(x)));
	}
	console.log();

	console.log("constGlobalInt64Map size: " + String(constGlobalInt64Map.size));
	for (let x of constGlobalInt64Map.keys()) {
		console.log(x + " => " + String(constGlobalInt64Map.get(x)));
	}
	console.log();

	console.log("constGlobalDoubleMap size: " + String(constGlobalDoubleMap.size));
	for (let x of constGlobalDoubleMap.keys()) {
		console.log(x + " => " + String(constGlobalDoubleMap.get(x)));
	}
	console.log();

	console.log("intMap size: " + String(intMap.size));
	console.log(Utils.mapToString(intMap));

	console.log("doubleMap size: " + String(doubleMap.size));
	console.log(Utils.mapToString(doubleMap));

	console.log("constInt64Map size: " + String(constInt64Map.size));
	console.log(Utils.mapToString(constInt64Map));

	console.log("int32Map size: " + String(int32Map.size));
	console.log(Utils.mapToString(int32Map));

	console.log("int16Map size: " + String(int16Map.size));
	console.log(Utils.mapToString(int16Map));

	let doubleMap2 = doubleMap;
	console.log("doubleMap2 size: " + String(doubleMap2.size));
	console.log(Utils.mapToString(doubleMap2));

	process.stdout.write("Double everything: ");
	for (let x of doubleMap2.keys()) {
		doubleMap2.set(x, doubleMap2.get(x) * 2);
	}
	console.log(Utils.mapToString(doubleMap2));
	console.log("Original: " + Utils.mapToString(doubleMap));
	console.log();

	console.log("Before isEmpty: " + String(Utils.isEmpty(doubleMap2)));
	doubleMap2.clear();
	console.log("After isEmpty: " + String(Utils.isEmpty(doubleMap2)));

	console.log("bubbaMapFunc(5)");
	let bubbaMap = bubbaMapFunc(5);
	console.log(Utils.mapToString(bubbaMap));

	console.log("bubbaPassMapFunc");
	doubleMap = constGlobalDoubleMap;
	console.log(String(bubbaPassMapFunc(doubleMap)));

	console.log("bubbaPassMapFunc2");
	doubleMap = constGlobalDoubleMap;
	doubleMap2 = bubbaPassMapFunc2(doubleMap);
	let size = doubleMap.size;
	console.log(Utils.mapToString(doubleMap));
	size = doubleMap2.size;
	console.log(Utils.mapToString(doubleMap2));

	console.log("bubbaPassMapFunc3");
	doubleMap = constGlobalDoubleMap;
	doubleMap2 = bubbaPassMapFunc3(doubleMap);
	size = doubleMap.size;
	console.log("doubleMap size: " + String(size));
	console.log(Utils.mapToString(doubleMap));
	size = doubleMap2.size;
	console.log("doubleMap2 size: " + String(size));
	console.log(Utils.mapToString(doubleMap2));

	console.log("Remove pi");
	doubleMap2.delete("pi");
	console.log(Utils.mapToString(doubleMap2));
	console.log("Remove e");
	doubleMap2.delete("e");
	console.log(Utils.mapToString(doubleMap2));
	console.log("Remove bubba");
	doubleMap2.delete("bubba");
	console.log(Utils.mapToString(doubleMap2));

	keys = Array.from(doubleMap2.keys());
	console.log(Utils.listToString(keys));
	keys = Array.from(doubleMap2.keys()).sort();
	console.log(Utils.listToString(keys));
}
main().catch( e => { console.error(e) } );
