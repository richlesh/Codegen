#!/usr/bin/env node;
const assert = require('assert');

function testfunc(i) {
	const j = Math.sqrt(i);
	return j;
}
const main = async () => {
	let i = 3.0;
	i = testfunc(i);
	console.log(i);
	assert(i > 0.0, "i > 0.0");
	assert(i > 0.0, "i > 0.0");
	assert(i > 0.0, "i > 0.0");
	assert(i > 0.0, "i > 0.0");
	assert(i < 0.0, "i must be negative!");
}
main().catch( e => { console.error(e) } );
