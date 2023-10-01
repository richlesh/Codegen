<<<<<<<<<<<<<<<<<<<< File
#!/usr/bin/env node;
<<<<<<<<<<<<<<<<<<<< Comments
#!/usr/bin/env node;
// This is a comment
/******************************************************************************
 * This is a
 * multi-line
 * comment
 *****************************************************************************/
<<<<<<<<<<<<<<<<<<<< ScalarDecl
#!/usr/bin/env node;
var i = 32, j = -64, k;
class Class1 {
	static s, t = "hello", u = "bye";
}
const main = async () => {
	let f = 32.0, g, h = -128.0;
}
main().catch( e => { console.error(e) } );
<<<<<<<<<<<<<<<<<<<< ListDecl
#!/usr/bin/env node;
var a = Array(32).fill(null);
var b = a;
var c = [1, 2, 3, 4];
var d = [1, 5, 9];
var e = [];

class Class1 {
	a = new Array[32];
	b = this.a;
	c = [1, 2, 3, 4];
	d = [1, 5, 9];
	e = [];
}
const main = async () => {
	let a = Array(32).fill(null);
	let b = a;
	let c = [1, 2, 3, 4];
	let d = [1, 5, 9];
	let e = [];
}
main().catch( e => { console.error(e) } );
<<<<<<<<<<<<<<<<<<<< MapDecl
#!/usr/bin/env node;
var a = new Map();
var b = a;
var c = new Map([
	["a", 1],
	["b", 2],
	["c", 3]
]);
var d = new Map([
	["a", 1],
	["b", 5],
	["c", 9]
]);

class Class1 {
	#a = new Map();
	#b = this.#a;
	#c = new Map([
		["a", 1],
		["b", 2],
		["c", 3]
	]);
	#d = new Map([
		["a", 1],
		["b", 5],
		["c", 9]
	]);
}
const main = async () => {
	let a = new Map();
	let b = a;
	let c = new Map([
		["a", 1],
		["b", 2],
		["c", 3]
	]);
	let d = new Map([
		["a", 1],
		["b", 5],
		["c", 9]
	]);
}
main().catch( e => { console.error(e) } );
<<<<<<<<<<<<<<<<<<<< TupleDecl
#!/usr/bin/env node;
var c = [1, 3.1415, "hello"];
var d = [1, 3.1415, "hello"];

class Class1 {
	c = [1, 3.1415, "hello"];
	d = [1, 3.1415, "hello"];
}
const main = async () => {
	let c = [1, 3.1415, "hello"];
	let d = [1, 3.1415, "hello"];
	let a;
	let b;
	let s;
	[a, b, s] = c;
}
main().catch( e => { console.error(e) } );
<<<<<<<<<<<<<<<<<<<< ClassDecl
#!/usr/bin/env node;
class Class1 {
	Color = Object.freeze({
		RED: 0,
		GREEN: 1,
		BLUE: 2
	});
// comment 1
	s;
/******************************************************************************
 * 		line 1
 * 		line 2
 * 		line 3
 *****************************************************************************/
	#i = 326;
	constructor(x, s) {
		this.#i = x;
		this.s = s;
	}
	getInt() {
		return this.#i;
	}
	getString() {
		return this.s;
	}
}
const main = async () => {
	let o = new Class1(3, "Hello");
	let a = o.#getInt();
	let s = o.#getString();
}
main().catch( e => { console.error(e) } );
<<<<<<<<<<<<<<<<<<<< FuncDecl
#!/usr/bin/env node;
function Func1(a, b) {
	return b ? a : 0;
}
const main = async () => {
	let a = Func1(326, true);
	a = Func1(326, false);
}
main().catch( e => { console.error(e) } );
<<<<<<<<<<<<<<<<<<<< Case
#!/usr/bin/env node;
const AN_INT_CONST = 3;
function func1AndFunc2(anInt, aBool) {
	return aBool ? anInt : 0;
}
const ColorRedGreenBlue = Object.freeze({
	RED_GREEN: 0,
	GREEN_BLUE: 1,
	BLUE_GREEN: 2
});
class ClassOneTwo {
	aStringMember;
	#anIntMember = 326;
	constructor(xArg, sArg) {
		this.#anIntMember = xArg;
		this.s = sArg;
	}
	getInt() {
		return this.#anIntMember;
	}
	getString() {
		return this.aStringMember;
	}
}
const main = async () => {
	let abcDef = func1AndFunc2(326, true);
	abcDef = func1AndFunc2(326, false);
	abcDef = AN_INT_CONST;
	let anObject = new ClassOneTwo(3, "Hello");
	let anInt = anObject.#getInt();
	let aString = anObject.#getString();
	let colorRedGreenBlue = ColorRedGreenBlue.GREEN_BLUE;
}
main().catch( e => { console.error(e) } );
<<<<<<<<<<<<<<<<<<<< Print
#!/usr/bin/env node;
var i = 32, j = -64;
const main = async () => {
	let f = 32.0, h = -128.0;
	let s = "Hello";
	process.stdout.write(i + j);
	console.log(f + h);
	console.log(s);
	process.stdout.write(i + s + f);
	console.log();
	process.stdout.write(s + h + j);
	console.log();
	i = 64;
	j = 128;
	console.log(i + j + "Goodbye");
	console.log("Goodbye" + h + f);
}
main().catch( e => { console.error(e) } );
<<<<<<<<<<<<<<<<<<<< If
#!/usr/bin/env node;
const main = async () => {
	let f = 32.0;
	if (f < 64) {
		console.log("Less");
	}
	if (f < 64) {
		console.log("Less");
	} else {
		console.log("Equal or More");
	}
	if (f < 64) {
		console.log("Less");
	} else if (f > 64) {
		console.log("More");
	} else {
		console.log("Equal");
	}
}
main().catch( e => { console.error(e) } );
<<<<<<<<<<<<<<<<<<<< Eval
#!/usr/bin/env node;
const main = async () => {
	console.log("True");
	console.log("2");
	console.log("2");
	console.log("!2");
	console.log("3");
}
main().catch( e => { console.error(e) } );
<<<<<<<<<<<<<<<<<<<< While
#!/usr/bin/env node;
const main = async () => {
	let i = 10;
	while (i > 0) {
		console.log(i);
		--i;
	}
	do {
		console.log(i);
		++i;
	} while (i < 10);
}
main().catch( e => { console.error(e) } );
<<<<<<<<<<<<<<<<<<<< For
#!/usr/bin/env node;
const main = async () => {
	let i = 10;
	for (i = 0; i <= 10; ++i) {
		console.log(i);
	}
	for (let j = 0; j < 10; j += 2) {
		console.log(j);
	}
	for (let d = 0.0; d < 10.0; ++d) {
		console.log(d);
	}
	for (i = 0; i < 10; ++i) {
		console.log(i);
		if (i === 5) {
			break;
		}
	}
	for (let j = 10; j > 0; --j) {
		console.log(j);
		if (i === 5) {
			continue;
		}
	}
}
main().catch( e => { console.error(e) } );
<<<<<<<<<<<<<<<<<<<< ForEach
#!/usr/bin/env node;
const main = async () => {
	let i = 10;
	let v = [1, 2, 3, 4];
	let s = "Hello";
	for (let i of v) {
		console.log(i);
	}
	for (let i of v) {
		console.log(i);
	}
	for (let c of s) {
		console.log(c);
	}
}
main().catch( e => { console.error(e) } );
<<<<<<<<<<<<<<<<<<<< Switch
#!/usr/bin/env node;
const main = async () => {
	let i = 10;
	let c = "A";
	let s = "Hello";
	switch (i) {
		case 1:
			++i;
			break;
		case 2:
			i += 2;
			break;
	}
	switch (c) {
		case "A":
		case "B":
		case "C":
			++i;
			break;
		case "D":
		case "E":
		case "F":
			i += 2;
			break;
		default:
			i += 3;
			break;
	}
	switch (s) {
		case "Hello":
			++i;
			break;
		case "Goodbye":
		case "Adios":
			i += 2;
			break;
		default:
			i += 3;
			break;
	}
}
main().catch( e => { console.error(e) } );
<<<<<<<<<<<<<<<<<<<< TryCatch
#!/usr/bin/env node;
const Utils = require('./Utils');

function func(i) {
	if (i < 0) {
		throw new Error("message");
	}
	return Math.sqrt(i);
}
const main = async () => {
	let i = 3;
	try {
		i = func(i);
		console.log(i);
	} catch (ex) {
		if (ex instanceof Utils.RuntimeError) {
			console.log("Runtime Exception");
		} else if (ex instanceof Error) {
			console.log("Runtime Exception");
		}
	}
}
main().catch( e => { console.error(e) } );
<<<<<<<<<<<<<<<<<<<< Asssertions
#!/usr/bin/env node;
const assert = require('assert');

function func(i) {
	assert(i >= 0, "Sqrt arg must be non-negative!");
	let j;
	j = Math.sqrt(i);
	assert(j >= 0, "Sqrt result must be non-negative!");
	return j;
}
const main = async () => {
	let i = 3;
	assert(i === 3, "i === 3");
	i = func(i);
	assert(i <= 3, "i <= 3");
	console.log(i);
}
main().catch( e => { console.error(e) } );
<<<<<<<<<<<<<<<<<<<<
