#!/usr/bin/env node;
/******************************************************************************
 * This program demonstrates regular expressions.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

const Utils = require('./Utils');

const main = async () => {
	const s = "Four score and seven years ago...";
	let reggie = /S.*E/i;
	console.log(["Match 1: ", Utils.defined(s.match(reggie))].join(''));
	console.log(["Match 2: ", Utils.defined(s.match(/\bs.*e\b/))].join(''));
	console.log(["Match 3: ", Utils.defined(s.match(/S...E/i))].join(''));
	console.log(["Match 4: ", Utils.defined(s.match(/b.d/))].join(''));

	let subgroups = [];
	reggie = /(\w+)\s*(\w+)/;
	subgroups = Utils.match(reggie, s);
	console.log(["Find First (with subgroups): ", Utils.listToString(subgroups)].join(''));
	subgroups = Utils.match(/(\w+)\s*(\w+)/, s);
	console.log(["Find First (with subgroups): ", Utils.listToString(subgroups)].join(''));

	let matches = [];
	reggie = /[ABC]/gi;
	matches = Utils.match(reggie, s);
	console.log(["Find All: (matches only)", Utils.listToString(matches)].join(''));
	matches = Utils.match(/\w+/g, s);
	console.log(["Find All: (matches only)", Utils.listToString(matches)].join(''));

	reggie = /\./;
	console.log(["Replace First 1: ", s.replace(reggie, "!")].join(''));
	console.log(["Replace First 2: ", s.replace(/\b...\b/, "???")].join(''));
	console.log(["Replace First 3: ", s.replace(/A.O/i, "???")].join(''));
	console.log(["Replace First 4: ", s.replace(/(\w+) (\w+)/, "$2 $1")].join(''));

	reggie = /\./g;
	console.log(["Replace All 1: ", s.replaceAll(reggie, "?")].join(''));
	console.log(["Replace All 2: ", s.replaceAll(/(\w+) (\w+)/g, "$2 $1")].join(''));

	reggie = / /;
	console.log(["Split 1: ", Utils.listToString(s.split(reggie))].join(''));
	console.log(["Split 2: ", Utils.listToString(s.split(/[eo]/))].join(''));
	console.log(["Split 3: ", Utils.listToString(s.split(/\s/))].join(''));
	console.log(["Split 4: ", Utils.listToString(s.split(/\W+/))].join(''));
}
main().catch( e => { console.error(e) } );

