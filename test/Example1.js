#!/usr/bin/env node;
/******************************************************************************
 * This program tests lists.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

const Utils = require('./Utils');

const globalStringList = ["ABC", "DEF", "GHI"];
const constGlobalInt16List = [1, 2, 3];
const globalBoolList = [true, false];
const constGlobalInt64List = [1, 2, 3];
const constGlobalDoubleList = [1.1, 2.2, 3.3, 4.4];

function bubbaListFunc(x) {
	let list = [];
	for (let i = 1; i <= x; ++i) {
		list.push(i);
	}
	return list;
}

function bubbaPassListFunc(list) {
	return list.length;
}

function bubbaPassListFunc2(list) {
	const size = list.length;
	for (let x = 0; x < size; ++x) {
		list[x] *= 2.0;
	}
}

function bubbaPassListFunc3(list) {
	const size = list.length;
	let newList = Array(size).fill(null);
	for (let x = 0; x < size; ++x) {
		newList[x] = list[x] * 3.0;
	}
	return newList;
}

function recursiveFunc(list, which) {
	const size = list.length;
	if (which < size) {
		console.log(list[which]);
		recursiveFunc(list, which + 1);
	}
}

function bubbaTestMacros(doubleList) {
	console.log(Utils.listToString(doubleList));
	console.log(["Contains 1.1: ", doubleList.includes(1.1)].join(''));
	console.log(["Contains 2.2: ", doubleList.includes(2.2)].join(''));

	console.log("Push/Pop");
	console.log(["Before isEmpty: ", (doubleList.length == 0)].join(''));
	console.log(["First: ", doubleList[0]].join(''));
	console.log(["Last: ", doubleList[doubleList.length - 1]].join(''));
	doubleList.length = 0;
	console.log(["After isEmpty: ", (doubleList.length == 0)].join(''));

	for (let x = 0.0; x < 10.0; ++x) {
		doubleList.push(x);
	}
	let size = doubleList.length;
	console.log(Utils.listToString(doubleList));
	for (let i = 0; i < size; ++i) {
		process.stdout.write([" ", doubleList.pop()].join(''));
	}
	console.log();

	console.log("Shift/Unshift");
	doubleList.length = 0;
	for (let x = 0.0; x < 10.0; ++x) {
		doubleList.unshift(x);
	}
	size = doubleList.length;
	console.log(Utils.listToString(doubleList));
	for (let i = 0; i < size; ++i) {
		process.stdout.write([" ", doubleList.shift()].join(''));
	}
	console.log();

}

// This is main

const main = async () => {
	let intList = Array(5).fill(null);
	let doubleList = [3.1, 3.2, 3.3];
	let constInt64List = [10, 11, 12];
	let int32List = [10, 9, 8];
	let int16List = [1, 2, 3];

	console.log(["globalStringList size: ", globalStringList.length].join(''));
	for (let x of globalStringList) {
		process.stdout.write([" ", x].join(''));
	}
	console.log();

	console.log(["constGlobalInt16List size: ", constGlobalInt16List.length].join(''));
	for (let x of constGlobalInt16List) {
		process.stdout.write([" ", x].join(''));
	}
	console.log();

	console.log(["globalBoolList size: ", globalBoolList.length].join(''));
	for (let x of globalBoolList) {
		process.stdout.write([" ", x].join(''));
	}
	console.log();

	console.log(["constGlobalInt64List size: ", constGlobalInt64List.length].join(''));
	for (let x of constGlobalInt64List) {
		process.stdout.write([" ", x].join(''));
	}
	console.log();

	console.log(["intList size: ", intList.length].join(''));
	console.log(Utils.listToString(intList));

	console.log(["doubleList size: ", doubleList.length].join(''));
	console.log(Utils.listToString(doubleList));

	console.log(["constInt64List size: ", constInt64List.length].join(''));
	console.log(Utils.listToString(constInt64List));

	console.log(["int32List size: ", int32List.length].join(''));
	console.log(Utils.listToString(int32List));

	console.log(["int16List size: ", int16List.length].join(''));
	console.log(Utils.listToString(int16List));

	let doubleList2 = [1.1, 2.2, 3.3];
	doubleList = doubleList2;
	console.log(["doubleList size: ", doubleList.length].join(''));
	console.log(Utils.listToString(doubleList));
	console.log();

	console.log("Double everything");
	for (let x = 0; x < doubleList.length; ++x) {
		doubleList[x] *= 2.0;
	}
	console.log(Utils.listToString(doubleList));
	console.log();

	console.log(["Contains 1.1: ", doubleList.includes(1.1)].join(''));
	console.log(["Contains 2.2: ", doubleList.includes(2.2)].join(''));

	console.log("Push/Pop");
	console.log(["Before isEmpty: ", (doubleList.length == 0)].join(''));
	console.log(["First: ", doubleList[0]].join(''));
	console.log(["Last: ", doubleList[doubleList.length - 1]].join(''));
	doubleList.length = 0;
	console.log(["After isEmpty: ", (doubleList.length == 0)].join(''));

	for (let x = 0.0; x < 10.0; ++x) {
		doubleList.push(x);
	}
	let size = doubleList.length;
	console.log(Utils.listToString(doubleList));
	for (let i = 0; i < size; ++i) {
		process.stdout.write([" ", doubleList.pop()].join(''));
	}
	console.log();

	console.log("Shift/Unshift");
	doubleList.length = 0;
	for (let x = 0.0; x < 10.0; ++x) {
		doubleList.unshift(x);
	}
	size = doubleList.length;
	console.log(Utils.listToString(doubleList));
	for (let i = 0; i < size; ++i) {
		process.stdout.write([" ", doubleList.shift()].join(''));
	}
	console.log();

	console.log("Typecast list");
	int32List = [1, 4, 9];
	console.log(["int32List size: ", int32List.length].join(''));
	console.log(Utils.listToString(int32List));

	console.log("bubbaListFunc(5)");
	let bubbaList = bubbaListFunc(5);
	console.log(Utils.listToString(bubbaList));

	recursiveFunc(bubbaList, 0);

	console.log("bubbaPassListFunc");
	doubleList = Utils.deepCopy(constGlobalDoubleList);
	console.log(bubbaPassListFunc(doubleList));

	console.log("bubbaPassListFunc2");
	doubleList = Utils.deepCopy(constGlobalDoubleList);
	bubbaPassListFunc2(doubleList);
	size = doubleList.length;
	console.log(Utils.listToString(doubleList));

	console.log("bubbaPassListFunc3");
	doubleList = Utils.deepCopy(constGlobalDoubleList);
	doubleList2 = bubbaPassListFunc3(doubleList);
	size = doubleList.length;
	console.log(Utils.listToString(doubleList));
	size = doubleList2.length;
	console.log(Utils.listToString(doubleList2));

	console.log("bubbaTestMacros");
	let macroList = [1.0, 1.1, 2.0, 3.0];
	bubbaTestMacros(macroList);
	console.log(Utils.listToString(macroList));
}
main().catch( e => { console.error(e) } );

