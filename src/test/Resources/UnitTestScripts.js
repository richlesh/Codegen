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
<<<<<<<<<<<<<<<<<<<<
