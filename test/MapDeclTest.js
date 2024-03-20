#!/usr/bin/env node;
const Utils = require('./Utils');

const sa = new Map();
const sb = new Map();
const sc = new Map();
const sd = new Map();
const se = new Map();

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
		this.#b = new Map(
			["d", 1],
			["e", 2],
			["f", 3]);
		this.#c = new Map(
			["g", 1],
			["h", 5],
			["i", 9]);
		this.#d = new Map();
		this.#e = new Map();
	}
}
const main = async () => {
	let ma = new Map();
	ma.set("red", 1);
	ma.set("blue", 2);
	let mb = Utils.deepCopy(ma);
	mb.set("yellow", 3);
	const mc = new Map([
		["g", 1],
		["h", 2],
		["i", 3]
	]);
	const md = new Map([
		["j", 1],
		["k", 5],
		["l", 9]
	]);
	console.log(Utils.mapToString(ma));
	console.log(Utils.mapToString(mb));
	console.log(Utils.mapToString(mc));
	console.log(Utils.mapToString(md));
	console.log(mb.get("blue"));
	console.log((mb.has("green") ? "TRUE" : "FALSE"));
}
main().catch( e => { console.error(e) } );
