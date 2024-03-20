#!/usr/bin/env node;
function Func1(f) {
	if (f < 64.0) {
		console.log("Less");
	}
	if (f < 64.0) {
		console.log("Less");
	} else {
		console.log("Equal or More");
	}
	if (f < 64.0) {
		console.log("Less");
	} else if (f > 64.0) {
		console.log("More");
	} else {
		console.log("Equal");
	}
}
const main = async () => {
	let f = 32.0;
	Func1(f);
	f = 64.0;
	Func1(f);
	f = 65.0;
	Func1(f);
}
main().catch( e => { console.error(e) } );
