#!/usr/bin/env node;
/******************************************************************************
 * This program tests classes.
 * 
 * Copyright © 2021 Richard Lesh.  All rights reserved.
 *****************************************************************************/

const Utils = require('./Utils');

class Temperature {
/******************************************************************************
 * Internal representation for Temperature is in Celsius
 *****************************************************************************/
	#temperatureInCelsius;
	static #CELSIUS_TO_KELVIN = 273.15;
	static #FAHRENHEIT_TO_RANKINE = 459.67;

	#privateInt;
	static #PRIVATE_STATIC_INT = 2;
	static #PRIVATE_STATIC_FINAL_INT = 4;
	protectedInt;
	static PROTECTED_STATIC_INT = 2;
	static PROTECTED_STATIC_FINAL_INT = 4;
	publicInt;
	static PUBLIC_STATIC_INT = 2;
	static PUBLIC_STATIC_FINAL_INT = 4;

	static KELVIN_TO_RANKINE = 1.8;

	static ratioRankineOverKelvin() {
		return Temperature.KELVIN_TO_RANKINE;
	}

// Constructor
	constructor(tempInCelsius) {
		this.#temperatureInCelsius = tempInCelsius;
		this.#privateInt = 5;
		this.protectedInt = 6;
		this.publicInt = 7;
	}

// Celsius getter
	getCelsius() {
		return this.#temperatureInCelsius;
	}

// Celsius setter
	setCelsius(temperatureInCelsius) {
		this.#temperatureInCelsius = temperatureInCelsius;
	}

// Kelvin getter
	getKelvin() {
		return this.getCelsius() + Temperature.#CELSIUS_TO_KELVIN;
	}

// Kelvin setter
	setKelvin(k) {
		this.setCelsius(k - Temperature.#CELSIUS_TO_KELVIN);
	}

// Rankine getter
	getRankine() {
		return this.getKelvin() * Temperature.KELVIN_TO_RANKINE;
	}

// Rankine setter
	setRankine(r) {
		this.setKelvin(r / Temperature.ratioRankineOverKelvin());
	}

// Fahrenheit getter
	getFahrenheit() {
		return this.getRankine() - Temperature.#FAHRENHEIT_TO_RANKINE;
	}

// Fahrenheit setter
	setFahrenheit(f) {
		this.setRankine(f + Temperature.#FAHRENHEIT_TO_RANKINE);
	}

}

class Stack {
	#stack = [];
	static #CLASS_STACK = [];

	constructor() {
		this.#stack = [];
	}

	push(i) {
		this.#stack.push(i);
	}

	pop() {
		return this.#stack.pop();
	}

	peek() {
		return this.#stack[this.#stack.length - 1];
	}

	size() {
		return this.#stack.length;
	}

	static classSize() {
		return Stack.#CLASS_STACK.length;
	}

	setStack(i, v) {
		if (this.#stack.length > i) {
			this.#stack[i] = v;
		}
	}

	getStack(i) {
		if (this.#stack.length > i) {
			return this.#stack[i];
		} else {
			return 0;
		}
	}
}

class Dictionary {
	#dictionary = new Map();
	static #PUBLIC_DICTIONARY = new Map();

	constructor() {
		this.#dictionary = new Map();
	}

	add(name, phone) {
		this.#dictionary.set(name, phone);
	}

	find(name) {
		return this.#dictionary.get(name);
	}
}

const Rank = Object.freeze({
	PRIVATE: 0,
	CAPTAIN: 1,
	GENERAL: 2
});

class NameAndRank {
	#data;
	static #STATIC_DATA = ["Bubba", Rank.GENERAL];
	#rank;
	#dict;

	constructor(name, rank) {
		let d = new Dictionary();
		d.add(name, "555-5555");
		this.#data = [name, rank];
		this.#rank = rank;
		this.#dict = d;
	}

	get() {
		return Utils.deepCopy(this.#data);
	}

	getRank() {
		return this.#rank;
	}

	toString() {
		let result = "";
		switch (this.#data[1]) {
			case Rank.PRIVATE:
				result = "Private ";
				break;
			case Rank.CAPTAIN:
				result = "Captain ";
				break;
			case Rank.GENERAL:
				result = "General ";
				break;
		}
		return [result, this.#data[0]].join('');
	}
}

const Color = Object.freeze({
	RED: 0,
	GREEN: 1,
	BLUE: 2
});

function passColorFunction(c) {
	let result = "";
	switch (c) {
		case Color.RED:
			result = "red";
			break;
		case Color.GREEN:
			result = "green";
			break;
		case Color.BLUE:
			result = "blue";
			break;
	}
	return result;
}

function returnColorFunction(i) {
	let result;
	switch (i) {
		case 10:
			result = Color.GREEN;
			break;
		case 20:
			result = Color.BLUE;
			break;
		default:
			result = Color.RED;
			break;
	}
	return result;
}

const main = async () => {
	let t = new Temperature(0.0);

	t.setFahrenheit(-40.0);
	console.log(Utils.format("Celcius: {0}", t.getCelsius()));
	console.log(Utils.format("Kelvin: {0}", t.getKelvin()));
	console.log(Utils.format("Fahrenheit: {0}", t.getFahrenheit()));
	console.log(Utils.format("Rankine: {0}", t.getRankine()));
	console.log(Utils.format("KELVIN_TO_RANKINE: {0}", Temperature.KELVIN_TO_RANKINE));
	console.log(Utils.format("Rankine/Kelvin: {0}", Temperature.ratioRankineOverKelvin()));
	console.log();

	let stack = new Stack();
	stack.push(1);
	stack.push(2);
	stack.push(3);
	console.log(stack.pop());
	console.log(stack.pop());
	console.log(stack.pop());

	let dict = new Dictionary();
	dict.add("Rich", "555-5555");
	console.log(dict.find("Rich"));

	let nar = new NameAndRank("Rich", Rank.GENERAL);
	let narTuple = nar.get();
	console.log(nar.toString());

	let c = Color.RED;
	if (c === Color.RED) {
		console.log("RED");
	}

	c = Color.BLUE;
	if (c === Color.RED) {
		console.log("RED");
	} else if (c === Color.GREEN) {
		console.log("GREEN");
	} else if (c === Color.BLUE) {
		console.log("BLUE");
	}

	console.log(passColorFunction(c));
	console.log(passColorFunction(Color.GREEN));
	console.log(Utils.intToEnum(Color, returnColorFunction(10)));
	console.log(Utils.intToEnum(Color, returnColorFunction(5)));
}
main().catch( e => { console.error(e) } );

