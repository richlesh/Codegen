#!/usr/bin/env node;
const Utils = require('./Utils');

const AN_INT_CONST = 3;
function func1AndFunc2(anInt, aBool) {
	return aBool ? anInt : 0;
}
const ColorRedGreenBlue = Object.freeze({
	RED_GREEN: 0,
	GREEN_BLUE: 1,
	BLUE_GREEN: 2,
	RED: 10,
	GREEN: 11,
	BLUE: 12
});
class ClassOneTwo {
	aStringMember;
	#anIntMember;
	static #aClassMember = 326;
	constructor(xArg, sArg) {
		this.#anIntMember = xArg;
		this.aStringMember = sArg;
	}
	getInt() {
		return this.#anIntMember;
	}
	getString() {
		return this.aStringMember;
	}
}
const main = async () => {
	let abcDef = func1AndFunc2(326, true);
	console.log(abcDef);
	abcDef = func1AndFunc2(326, false);
	console.log(abcDef);
	abcDef = AN_INT_CONST;
	console.log(abcDef);
	const anObject = new ClassOneTwo(3, "Hello");
	const anInt = anObject.getInt();
	const aString = anObject.getString();
	const colorRedGreenBlue = ColorRedGreenBlue.GREEN_BLUE;
	console.log(abcDef);
	console.log(anInt);
	console.log(aString);
	console.log(Utils.intToEnum(ColorRedGreenBlue, colorRedGreenBlue));
	console.log(ColorRedGreenBlue.BLUE);
}
main().catch( e => { console.error(e) } );
