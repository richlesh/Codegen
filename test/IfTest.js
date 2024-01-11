#!/usr/bin/env node;
const main = async () => {
	const f = 32.0;
	if (f < 64) {
		console.log("Less");
	}
	if (f < 64) {
		console.log("Less");
	} else {
		console.log("Equal or More");
	}
	if (f < 64) {
		console.log("Less");
	} else if (f > 64) {
		console.log("More");
	} else {
		console.log("Equal");
	}
}
main().catch( e => { console.error(e) } );
