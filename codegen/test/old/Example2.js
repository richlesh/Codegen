#!/usr/bin/env node;
/******************************************************************************
 * This program tests maps.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

const Utils = require('./Utils');

const globalStringMap = new Map([
	["first", "ABC"],
	["second", "DEF"],
	["third", "GHI"]
]);
const constGlobalInt32Map = new Map([
	[1, "first"],
	[2, "second"],
	[3, "third"]
]);
const globalBoolMap = new Map([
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
	const keys = Array.from(map.keys());
	for (let s of keys) {
		const y = map.get(s) * 2.0;
		map.set(s, y);
	}
}

function bubbaPassMapFunc3(map) {
	let newMap = new Map();
	const keys = Array.from(map.keys());
	for (let s of keys) {
		const y = map.get(s) * 3.0;
		newMap.set(s, y);
	}
	return newMap;
}

// This is main

const main = async () => {
	const intMap = new Map();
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
	const int32Map = new Map([
		[10, "ten"],
		[9, "nine"],
		[8, "eight"]
	]);
	const int16Map = new Map([
		["one", 1],
		["two", 2],
		["three", 3]
	]);

	let keys = Array.from(globalStringMap.keys());
	console.log(["globalStringMap size: ", keys.length].join(''));
	console.log(["globalStringMap keys: ", Utils.listToString(keys)].join(''));
	for (let x of globalStringMap.keys()) {
		console.log([x, " => ", globalStringMap.get(x)].join(''));
	}
	console.log();

	let keys2 = Array.from(constGlobalInt32Map.keys());
	console.log(["constGlobalInt32Map size: ", constGlobalInt32Map.size].join(''));
	console.log(["constGlobalInt32Map key size: ", keys2.length].join(''));
	console.log(["constGlobalInt32Map keys: ", Utils.listToString(keys2)].join(''));
	for (let x of constGlobalInt32Map.keys()) {
		console.log([x, " => ", constGlobalInt32Map.get(x)].join(''));
	}
	console.log();

	console.log(["globalBoolMap size: ", globalBoolMap.size].join(''));
	for (let x of globalBoolMap.keys()) {
		console.log([x, " => ", globalBoolMap.get(x)].join(''));
	}
	console.log();

	console.log(["constGlobalInt64Map size: ", constGlobalInt64Map.size].join(''));
	for (let x of constGlobalInt64Map.keys()) {
		console.log([x, " => ", constGlobalInt64Map.get(x)].join(''));
	}
	console.log();

	console.log(["constGlobalDoubleMap size: ", constGlobalDoubleMap.size].join(''));
	for (let x of constGlobalDoubleMap.keys()) {
		console.log([x, " => ", constGlobalDoubleMap.get(x)].join(''));
	}
	console.log();

	console.log(["intMap size: ", intMap.size].join(''));
	console.log(Utils.mapToString(intMap));

	console.log(["doubleMap size: ", doubleMap.size].join(''));
	console.log(Utils.mapToString(doubleMap));

	console.log(["constInt64Map size: ", constInt64Map.size].join(''));
	console.log(Utils.mapToString(constInt64Map));

	console.log(["int32Map size: ", int32Map.size].join(''));
	console.log(Utils.mapToString(int32Map));

	console.log(["int16Map size: ", int16Map.size].join(''));
	console.log(Utils.mapToString(int16Map));

	let doubleMap2 = Utils.deepCopy(doubleMap);
	console.log(["doubleMap2 size: ", doubleMap2.size].join(''));
	console.log(Utils.mapToString(doubleMap2));

	process.stdout.write("Double everything: ");
	keys = Array.from(doubleMap2.keys());
	for (let x of keys) {
		let y = doubleMap2.get(x) * 2.0;
		doubleMap2.set(x, y);
	}
	console.log(Utils.mapToString(doubleMap2));
	console.log(["Original: ", Utils.mapToString(doubleMap)].join(''));
	console.log();

	console.log(["Before isEmpty: ", Utils.isEmpty(doubleMap2)].join(''));
	doubleMap2.clear();
	console.log(["After isEmpty: ", Utils.isEmpty(doubleMap2)].join(''));

	console.log("bubbaMapFunc(5)");
	let bubbaMap = bubbaMapFunc(5);
	console.log(Utils.mapToString(bubbaMap));

	console.log("bubbaPassMapFunc");
	doubleMap = Utils.deepCopy(constGlobalDoubleMap);
	console.log(bubbaPassMapFunc(doubleMap));

	console.log("bubbaPassMapFunc2");
	doubleMap = Utils.deepCopy(constGlobalDoubleMap);
	bubbaPassMapFunc2(doubleMap);
	let size = doubleMap.size;
	console.log(Utils.mapToString(doubleMap));
	size = doubleMap2.size;
	console.log(Utils.mapToString(doubleMap2));

	console.log("bubbaPassMapFunc3");
	doubleMap = Utils.deepCopy(constGlobalDoubleMap);
	doubleMap2 = bubbaPassMapFunc3(doubleMap);
	size = doubleMap.size;
	console.log(["doubleMap size: ", size].join(''));
	console.log(Utils.mapToString(doubleMap));
	size = doubleMap2.size;
	console.log(["doubleMap2 size: ", size].join(''));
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

