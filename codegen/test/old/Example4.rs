/******************************************************************************
 * This program tests classes.
 * 
 * Copyright © 2021 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
extern crate lazy_static;
#[macro_use]
mod utils;
use num_enum::IntoPrimitive;
use num_enum::TryFromPrimitive;
use std::collections::HashMap;
use std::sync::atomic::AtomicIsize;

lazy_static! {
	static ref Stack_classStack:Vec<isize> = Vec::new();
	static ref Dictionary_publicDictionary:HashMap<String, String> = HashMap::new();
	static ref NameAndRank_staticData:(String, Rank) = ("Bubba".to_string(), Rank::General);
}
const Temperature_CELSIUS_TO_KELVIN:f64 = 273.15f64;
const Temperature_FAHRENHEIT_TO_RANKINE:f64 = 459.67f64;
static Temperature_Temperature_privateStaticInt:AtomicIsize = AtomicIsize::new(2);
const Temperature_privateStaticFinalInt:isize = 4;
static Temperature_Temperature_protectedStaticInt:AtomicIsize = AtomicIsize::new(2);
const Temperature_protectedStaticFinalInt:isize = 4;
static Temperature_Temperature_publicStaticInt:AtomicIsize = AtomicIsize::new(2);
const Temperature_publicStaticFinalInt:isize = 4;
const Temperature_KELVIN_TO_RANKINE:f64 = 1.8f64;

struct Temperature {
/******************************************************************************
 * Internal representation for Temperature is in Celsius
 *****************************************************************************/
	temperatureInCelsius:f64,

	privateInt:isize,
	protectedInt:isize,
	publicInt:isize,

// Constructor

// Celsius getter

// Celsius setter

// Kelvin getter

// Kelvin setter

// Rankine getter

// Rankine setter

// Fahrenheit getter

// Fahrenheit setter

}
impl Temperature {
	pub fn ratioROverK() -> f64 {
		return Temperature_KELVIN_TO_RANKINE;
	}
	fn new(tempInCelsius:f64) -> Temperature {
		Temperature {
			temperatureInCelsius: tempInCelsius,
			privateInt: 5,
			protectedInt: 6,
			publicInt: 7
		}
	}
	fn getCelsius(&mut self) -> f64 {
		return self.temperatureInCelsius;
	}
	fn setCelsius(&mut self, temperatureInCelsius:f64) -> () {
		self.temperatureInCelsius = temperatureInCelsius;
	}
	fn getKelvin(&mut self) -> f64 {
		return self.getCelsius() + Temperature_CELSIUS_TO_KELVIN;
	}
	fn setKelvin(&mut self, k:f64) -> () {
		self.setCelsius(k - Temperature_CELSIUS_TO_KELVIN);
	}
	fn getRankine(&mut self) -> f64 {
		return self.getKelvin() * Temperature_KELVIN_TO_RANKINE;
	}
	fn setRankine(&mut self, r:f64) -> () {
		self.setKelvin(r / Temperature::ratioROverK());
	}
	fn getFahrenheit(&mut self) -> f64 {
		return self.getRankine() - Temperature_FAHRENHEIT_TO_RANKINE;
	}
	fn setFahrenheit(&mut self, f:f64) -> () {
		self.setRankine(f + Temperature_FAHRENHEIT_TO_RANKINE);
	}
}

struct Stack {
	stack:Vec<isize>,

}
impl Stack {
	fn new() -> Stack {
		Stack {
			stack: Vec::new()
		}
	}
	fn push(&mut self, i:isize) -> () {
		self.stack.push(i);
	}
	fn pop(&mut self) -> isize {
		return self.stack.pop().unwrap();
	}
	fn peek(&mut self) -> isize {
		return *self.stack.last().unwrap();
	}
	fn size(&mut self) -> usize {
		return self.stack.len();
	}
	pub fn classSize() -> usize {
		return Stack_classStack.len();
	}
	fn setStack(&mut self, i:usize, v:isize) -> () {
		if self.stack.len() > i {
			self.stack[i] = v;
		}
	}
	fn getStack(&mut self, i:usize) -> isize {
		if self.stack.len() > i {
			return self.stack[i];
		} else {
			return 0;
		}
	}
}

struct Dictionary {
	dictionary:HashMap<String, String>,

}
impl Dictionary {
	fn new() -> Dictionary {
		Dictionary {
			dictionary: HashMap::new()
		}
	}
	fn add(&mut self, name:&str, phone:&str) -> () {
		self.dictionary.insert(name.to_string(), phone.to_string());
	}
	fn find(&mut self, name:&str) -> String {
		return self.dictionary.get(name).unwrap().to_string();
	}
}

enum_str! {
enum Rank {
	Private = 0,
	Captain = 1,
	General = 2,
}
}

struct NameAndRank {
	data:(String, Rank),
	rank:Rank,
	dict:Dictionary,

}
impl NameAndRank {
	fn new(name:&str, rank:Rank) -> NameAndRank {
		let mut d:Dictionary = Dictionary::new();
		d.add(name, "555-5555");
		NameAndRank {
			data: (name.to_string(), rank),
			rank: rank,
			dict: d
		}
	}
	fn get(&mut self) -> (String, Rank) {
		return self.data.clone();
	}
	fn getRank(&mut self) -> Rank {
		return self.rank;
	}
	fn toString(&mut self) -> String {
		let mut result:&str = "";
		match self.data.1 {
			Rank::Private => {
				result = "Private ";
			}
			Rank::Captain => {
				result = "Captain ";
			}
			Rank::General => {
				result = "General ";
			}
			_ => todo!()
		}
		return result.to_string() + &self.data.0;
	}
}

enum_str! {
enum Color {
	red = 0,
	green = 1,
	blue = 2,
}
}

fn passColorFunction(c:Color) -> String {
	let mut result:&str = "";
	match c {
		Color::red => {
			result = "red";
		}
		Color::green => {
			result = "green";
		}
		Color::blue => {
			result = "blue";
		}
		_ => todo!()
	}
	return result.to_string();
}

fn returnColorFunction(i:isize) -> Color {
	let mut result:Color;
	match i {
		10 => {
			result = Color::green;
		}
		20 => {
			result = Color::blue;
		}
		_ => {
			result = Color::red;
		}
	}
	return result;
}

fn main() {
	let mut t:Temperature = Temperature::new(0.0f64);

	t.setFahrenheit(-40.0f64);
	println!("{}", format!("Celcius: {0}", t.getCelsius()));
	println!("{}", format!("Kelvin: {0}", t.getKelvin()));
	println!("{}", format!("Fahrenheit: {0}", t.getFahrenheit()));
	println!("{}", format!("Rankine: {0}", t.getRankine()));
	println!("{}", format!("KELVIN_TO_RANKINE: {0}", Temperature_KELVIN_TO_RANKINE));
	println!("{}", format!("Rankine/Kelvin: {0}", Temperature::ratioROverK()));
	println!("");

	let mut stack:Stack = Stack::new();
	stack.push(1);
	stack.push(2);
	stack.push(3);
	println!("{}", stack.pop());
	println!("{}", stack.pop());
	println!("{}", stack.pop());

	let mut dict:Dictionary = Dictionary::new();
	dict.add("Rich", "555-5555");
	println!("{}", dict.find("Rich"));

	let mut nar:NameAndRank = NameAndRank::new("Rich", Rank::General);
	let mut narTuple = nar.get();
	println!("{}", nar.toString());

	let mut c:Color = Color::red;
	if c == Color::red {
		println!("RED");
	}

	c = Color::blue;
	if c == Color::red {
		println!("RED");
	} else if c == Color::green {
		println!("GREEN");
	} else if c == Color::blue {
		println!("BLUE");
	}

	println!("{}", passColorFunction(c));
	println!("{}", passColorFunction(Color::green));
	println!("{}", returnColorFunction(10).name());
	println!("{}", returnColorFunction(5).name());
}

