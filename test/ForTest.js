#!/usr/bin/env node;
const main = async () => {
	let i = 10;
	for (i = 0; i <= 10; ++i) {
		console.log(i);
	}
	for (let j = 0; j < 10; j += 2) {
		console.log(j);
	}
	for (let d = 0.0; d < 10.0; ++d) {
		console.log(d);
	}
	for (i = 0; i < 10; ++i) {
		if (i === 5) {
			break;
		}
		console.log(i);
	}
	for (let j = 10; j > 0; --j) {
		if (i === 5) {
			continue;
		}
		console.log(j);
	}
}
main().catch( e => { console.error(e) } );
