#!/usr/bin/env node;
const Utils = require('./Utils');

const ColorRedGreenBlue = Object.freeze({
	RED_GREEN: 0,
	GREEN_BLUE: 1,
	BLUE_GREEN: 2,
	RED: 10,
	GREEN: 11,
	BLUE: 12
});
const DaysOfWeek = Object.freeze({
	MONDAY: 0,
	TUESDAY: 1,
	WEDNESDAY: 2,
	THURSDAY: 3,
	FRIDAY: 4,
	SATURDAY: 5,
	SUNDAY: 6
});
const main = async () => {
	console.log(Utils.intToEnum(ColorRedGreenBlue, ColorRedGreenBlue.GREEN_BLUE));
	let value = ColorRedGreenBlue.GREEN_BLUE;
	console.log(value);
	console.log(Utils.intToEnum(ColorRedGreenBlue, ColorRedGreenBlue.BLUE));
	value = ColorRedGreenBlue.BLUE;
	console.log(value);
	console.log(Utils.intToEnum(DaysOfWeek, DaysOfWeek.TUESDAY));
	value = DaysOfWeek.THURSDAY;
	console.log(value);
	const dow = DaysOfWeek.WEDNESDAY;
	console.log(Utils.intToEnum(DaysOfWeek, dow));
	value = dow;
	console.log(value);
	const color = 12;
	console.log(Utils.intToEnum(ColorRedGreenBlue, color));
	value = color;
	console.log(value);
	const dow2 = 3;
	console.log(Utils.intToEnum(DaysOfWeek, dow2));
	value = dow2;
	console.log(value);
	let b = dow === dow2;
	console.log((b ? "TRUE" : "FALSE"));
	b = dow === DaysOfWeek.WEDNESDAY;
	console.log((b ? "TRUE" : "FALSE"));
}
main().catch( e => { console.error(e) } );
