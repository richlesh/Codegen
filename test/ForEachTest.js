#!/usr/bin/env node;
const main = async () => {
	const v = [1, 2, 3, 4];
	const s = "Hello";
	for (let i of v) {
		console.log(i);
	}
	for (let i of v) {
		console.log(i);
	}
	for (let c of s) {
		console.log(c);
	}
}
main().catch( e => { console.error(e) } );
