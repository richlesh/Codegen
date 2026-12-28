#!/usr/bin/env node;
function Func1(a, b) {
	return b ? a : 0;
}
function Func2(s) {
	return [s, "!"].join('');
}
const main = async () => {
	let a = Func1(326, true);
	console.log(a);
	a = Func1(326, false);
	console.log(a);
	const s = "Hello";
	const s2 = Func2(s);
	const s3 = Func2("Goodbye");
	console.log(s2);
	console.log(s3);
}
main().catch( e => { console.error(e) } );
