#!/usr/bin/env node;
/******************************************************************************
 * This program demonstrates regular expressions.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

const Utils = require('./Utils');

const main = async () => {
	let s = "Four score and seven years ago...";
	let reggie = /S.*E/i;
	console.log("Match 1: " + String(Utils.defined(s.match(reggie))));
	console.log("Match 2: " + String(Utils.defined(s.match(/\bs.*e\b/))));
	console.log("Match 3: " + String(Utils.defined(s.match(/S...E/i))));
	console.log("Match 4: " + String(Utils.defined(s.match(/b.d/))));

	let subgroups = [];
	reggie = /(\w+)\s*(\w+)/;
	subgroups = Utils.match(reggie, s);
	console.log("Find First (with subgroups): " + Utils.listToString(subgroups));
	subgroups = Utils.match(/(\w+)\s*(\w+)/, s);
	console.log("Find First (with subgroups): " + Utils.listToString(subgroups));

	let matches = [];
	reggie = /[ABC]/gi;
	matches = Utils.match(reggie, s);
	console.log("Find All: (matches only)" + Utils.listToString(matches));
	matches = Utils.match(/\w+/g, s);
	console.log("Find All: (matches only)" + Utils.listToString(matches));

	reggie = /\./;
	console.log("Replace First 1: " + s.replace(reggie, "!"));
	console.log("Replace First 2: " + s.replace(/\b...\b/, "???"));
	console.log("Replace First 3: " + s.replace(/A.O/i, "???"));
	console.log("Replace First 4: " + s.replace(/(\w+) (\w+)/, "$2 $1"));

	reggie = /\./g;
	console.log("Replace All 1: " + s.replaceAll(reggie, "?"));
	console.log("Replace All 2: " + s.replaceAll(/(\w+) (\w+)/g, "$2 $1"));

	reggie = / /;
	console.log("Split 1: " + Utils.listToString(s.split(reggie)));
	console.log("Split 2: " + Utils.listToString(s.split(/[eo]/)));
	console.log("Split 3: " + Utils.listToString(s.split(/\s/)));
	console.log("Split 4: " + Utils.listToString(s.split(/\W+/)));
}
main().catch( e => { console.error(e) } );
