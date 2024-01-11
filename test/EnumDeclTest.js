#!/usr/bin/env node;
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
	console.log(ColorRedGreenBlue.GREEN_BLUE);
	console.log(ColorRedGreenBlue.GREEN_BLUE);
	console.log(ColorRedGreenBlue.GREEN_BLUE);
	console.log(ColorRedGreenBlue.BLUE);
	console.log(ColorRedGreenBlue.BLUE);
	console.log(ColorRedGreenBlue.BLUE);
	console.log(DaysOfWeek.TUESDAY);
	console.log(DaysOfWeek.THURSDAY);
}
main().catch( e => { console.error(e) } );
