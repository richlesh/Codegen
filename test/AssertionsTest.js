#!/usr/bin/env node;
const assert = require('assert');

function testfunc(i) {
	assert(i >= 0.0, "Sqrt arg must be non-negative!");
	let j;
	j = Math.sqrt(i);
	assert(j >= 0.0, "Sqrt result must be non-negative!");
	return j;
}
const main = async () => {
	let i = 3.0;
	assert(i === 3.0, "i === 3.0");
	i = testfunc(i);
	assert(i <= 3.0, "i <= 3.0");
	console.log(i);
}
main().catch( e => { console.error(e) } );
