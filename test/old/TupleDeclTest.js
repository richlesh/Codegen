#!/usr/bin/env node;
const Utils = require('./Utils');

const SC = [1, 3.1415, "hello"];
const SD = [326, 1.618, "goodbye"];

class Class1 {
	#c;
	#d;
	constructor() {
		this.#c = [1, 3.1415, "hello"];
		this.#d = [326, 1.618, "goodbye"];
	}
}
const main = async () => {
	const c = Utils.deepCopy(SC);
	const d = [326, 1.618, "goodbye"];
	let a;
	let b;
	let s;
	console.log(Utils.tupleToString(c));
	[a, b, s] = c;
	console.log([a, " ", b, " ", s].join(''));
	console.log(Utils.tupleToString(d));
	[a, b, s] = d;
	console.log([a, " ", b, " ", s].join(''));
}
main().catch( e => { console.error(e) } );
