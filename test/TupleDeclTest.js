#!/usr/bin/env node;
const Utils = require('./Utils');

var c = [1, 3.1415, "hello"];
var d = [1, 3.1415, "hello"];

class Class1 {
	c = [1, 3.1415, "hello"];
	d = [326, 1.618, "goodbye"];
}
const main = async () => {
	const c = [1, 3.1415, "hello"];
	const d = [326, 1.618, "goodbye"];
	let a;
	let b;
	let s;
	console.log(String(c));
	[a, b, s] = c;
	console.log([a, " ", b, " ", s].join(''));
	console.log(d);
	[a, b, s] = d;
	console.log([a, " ", b, " ", s].join(''));
}
main().catch( e => { console.error(e) } );
