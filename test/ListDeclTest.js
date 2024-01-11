#!/usr/bin/env node;
const Utils = require('./Utils');

var a = [1, 2, 3];
var b = a;
var c = [];
var d = [];
var e = [];

class Class1 {
	#a = [];
	#b = [];
	#c = [];
	#d = [];
	#e = [];
	constructor() {
		this.#a = new List();
		this.#b = this.#a;
		this.#c = new List(1, 2, 3, 4);
		this.#d = new List(1, 5, 9);
		this.#e = new List();
	}
}
const main = async () => {
	const ma = Array(32).fill(null);
	const mb = ma;
	const mc = [1, 2, 3, 4];
	const md = [1, 5, 9];
	const me = [];
	console.log(String(ma));
	console.log(mb);
	console.log(mc);
	console.log(md);
	console.log(me);
}
main().catch( e => { console.error(e) } );
