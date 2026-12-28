#!/usr/bin/env node;
const main = async () => {
	let i = 10;
	while (i > 0) {
		console.log(i);
		--i;
	}
	do {
		console.log(i);
		++i;
	} while (i < 10);
}
main().catch( e => { console.error(e) } );
