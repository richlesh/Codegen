#!/usr/bin/env node;
function Func1(i) {
	switch (i) {
		case 1:
			console.log(1);
			break;
		case 2:
			console.log(2);
			break;
	}
}
function Func2(c) {
	switch (c) {
		case "A":
		case "B":
		case "C":
			console.log("ABC");
			break;
		case "D":
		case "E":
		case "F":
			console.log("DEF");
			break;
		default:
			console.log("Default");
			break;
	}
}
function Func3(s) {
	switch (s) {
		case "Hello":
			console.log("Hello");
			break;
		case "Goodbye":
		case "Adios":
			console.log("Chao");
			break;
		default:
			console.log("Default");
			break;
	}
}
const main = async () => {
	let i = 1;
	Func1(i);
	i = 2;
	Func1(i);
	let c = "A";
	Func2(c);
	c = "B";
	Func2(c);
	c = "C";
	Func2(c);
	Func2("D");
	Func2("E");
	Func2("F");
	Func2("G");
	let s = "Hello";
	Func3(s);
	s = "Adios";
	Func3(s);
	Func3("Nothing");
}
main().catch( e => { console.error(e) } );
