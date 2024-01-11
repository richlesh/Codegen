#!/usr/bin/env node;
const Utils = require('./Utils');

var a = new Map();
var b = new Map();
var c = new Map();
var d = new Map();
var e = new Map();

class Class1 {
	#a = new Map();
	#b = new Map();
	#c = new Map();
	#d = new Map();
	#e = new Map();
	constructor() {
		this.#a = new Map(
			["a", 1],
			["b", 2],
			["c", 3]);
		this.#b = this.#a;
		this.#c = new Map(
			["a", 1],
			["b", 5],
			["c", 9]);
		this.#d = new Map();
		this.#e = new Map();
	}
}
const main = async () => {
	const ma = new Map();
	const mb = ma;
	const mc = new Map([
		["a", 1],
		["b", 2],
		["c", 3]
	]);
	const md = new Map([
		["a", 1],
		["b", 5],
		["c", 9]
	]);
	console.log(String(ma));
	console.log(mb);
	console.log(mc);
	console.log(md);
}
main().catch( e => { console.error(e) } );
