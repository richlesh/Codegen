#!/usr/bin/env node;
function Func1(a, b) {
	return b ? a : 0;
}
const main = async () => {
	let a = Func1(326, true);
	a = Func1(326, false);
	console.log(a);
}
main().catch( e => { console.error(e) } );
