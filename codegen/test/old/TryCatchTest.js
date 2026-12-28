#!/usr/bin/env node;
const Utils = require('./Utils');

function testfunc(i) {
	if (i < 0.0) {
		throw new Utils.InvalidArgumentError("message");
	}
	return Math.sqrt(i);
}
const main = async () => {
	let i = 3.0;
	try {
		i = testfunc(i);
		console.log(i);
	} catch (ex) {
		if (ex instanceof Utils.InvalidArgumentError) {
			console.log("Invalid Argument Exception");
		} else if (ex instanceof Utils.RuntimeError) {
			console.log("Runtime Exception");
		} else if (ex instanceof Error) {
			console.log("Basic Exception");
		} else if (ex instanceof Error) {
			console.log("... Exception");
		}
	}
}
main().catch( e => { console.error(e) } );
