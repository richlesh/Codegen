#!/usr/bin/env node;
const main = async () => {
	let i = 10;
	const c = "A";
	const s = "Hello";
	switch (i) {
		case 1:
			++i;
			break;
		case 2:
			i += 2;
			break;
	}
	switch (c) {
		case "A":
		case "B":
		case "C":
			++i;
			break;
		case "D":
		case "E":
		case "F":
			i += 2;
			break;
		default:
			i += 3;
			break;
	}
	switch (s) {
		case "Hello":
			++i;
			break;
		case "Goodbye":
		case "Adios":
			i += 2;
			break;
		default:
			i += 3;
			break;
	}
}
main().catch( e => { console.error(e) } );
