#!/usr/bin/env node;
var i = 32, j = -64;
const main = async () => {
	const f = 32.0, h = -128.0;
	const s = "Hello";
	process.stdout.write([i, j].join(''));
	console.log([f, h].join(''));
	console.log(s);
	process.stdout.write([i, s, f].join(''));
	console.log();
	process.stdout.write([s, h, j].join(''));
	console.log();
	i = 64;
	j = 128;
	console.log([i, j, "Goodbye"].join(''));
	console.log(["Goodbye", h, f].join(''));
}
main().catch( e => { console.error(e) } );
