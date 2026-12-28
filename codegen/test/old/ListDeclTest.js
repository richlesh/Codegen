#!/usr/bin/env node;
const Utils = require('./Utils');

const SA = [1, 2, 3];
const SB = SA.slice();
const SC = [1, 4, 9];
const SD = Array(10).fill(null);
const SE = [];

class Class1 {
	#ma = [];
	#mb = [];
	#mc = [];
	constructor() {
		this.#ma = new List();
		this.#mb = new List(1, 2, 3, 4);
		this.#mc = new List(1, 5, 9);
	}
}
const main = async () => {
	let a = Array(16).fill(null);
	a.push(10);
	a.push(20);
	a.push(30);
	a.pop();
	let b = Utils.deepCopy(a);
	const c = [1, 2, 3, 4];
	const d = [1, 4, 9, 16];
	const e = [];
	let f = a.slice();

	b[0] = 1;
	b[1] = 2;
	f[0] = 3;
	console.log(Utils.listToString(SA));
	console.log(Utils.listToString(SB));
	console.log(Utils.listToString(SC));
	console.log(Utils.listToString(SD));
	console.log(Utils.listToString(SE));

	console.log(Utils.listToString(a));
	console.log(Utils.listToString(b));
	console.log(Utils.listToString(c));
	console.log(Utils.listToString(d));
	console.log(Utils.listToString(e));
	console.log(Utils.listToString(f));
}
main().catch( e => { console.error(e) } );
