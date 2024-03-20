#!/usr/bin/env node;
const i = 32;
const j = -64;
const main = async () => {
	const b = true;
	const B = false;
	const f = 32.0;
	const h = -128.0;
	const s = "Hello";
	console.log([(b ? "TRUE" : "FALSE"), " ", (B ? "TRUE" : "FALSE")].join(''));
	process.stdout.write([i, " ", j].join(''));
	console.log([f, " ", h].join(''));
	console.log(s);
	process.stdout.write([i, " ", s, " ", f].join(''));
	console.log();
	process.stdout.write([s, " ", h, " ", j].join(''));
	console.log();
	console.log([i, " ", j, " ", "Goodbye"].join(''));
	console.log(["Goodbye", " ", h, " ", f].join(''));
}
main().catch( e => { console.error(e) } );
