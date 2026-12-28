/******************************************************************************
 * This program tests classes.
 * 
 * Copyright © 2021 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#![allow(unused_assignments)]
#[macro_use]
extern crate lazy_static;
#[macro_use]
mod utils;
use num_enum::IntoPrimitive;
use num_enum::TryFromPrimitive;
use std::collections::HashMap;
use std::sync::atomic::AtomicIsize;

lazy_static! {
	static ref Stack_CLASS_STACK:Vec<isize> = Vec::new();
	static ref Dictionary_PUBLIC_DICTIONARY:HashMap<String, String> = HashMap::new();
	static ref NameAndRank_STATIC_DATA:(String, Rank) = (String::from("Bubba"), Rank::General);
}
const Temperature_CELSIUS_TO_KELVIN:f64 = 273.15f64;
const Temperature_FAHRENHEIT_TO_RANKINE:f64 = 459.67f64;
static Temperature_PRIVATE_STATIC_INT:AtomicIsize = AtomicIsize::new(2);
const Temperature_PRIVATE_STATIC_FINAL_INT:isize = 4;
static Temperature_PROTECTED_STATIC_INT:AtomicIsize = AtomicIsize::new(2);
const Temperature_PROTECTED_STATIC_FINAL_INT:isize = 4;
static Temperature_PUBLIC_STATIC_INT:AtomicIsize = AtomicIsize::new(2);
const Temperature_PUBLIC_STATIC_FINAL_INT:isize = 4;
const Temperature_KELVIN_TO_RANKINE:f64 = 1.8f64;

struct Temperature {
/******************************************************************************
 * Internal representation for Temperature is in Celsius
 *****************************************************************************/
	temperature_in_celsius:f64,

	private_int:isize,
	protected_int:isize,
	public_int:isize,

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
	pub fn ratio_rankine_over_kelvin() -> f64 {
		return Temperature_KELVIN_TO_RANKINE;
	}
	fn new(temp_in_celsius:f64) -> Temperature {
		let mut temperature_in_celsius:f64 = temp_in_celsius;
		let mut private_int:isize = 5;
		let mut protected_int:isize = 6;
		let mut public_int:isize = 7;
		Temperature {
			temperature_in_celsius: temperature_in_celsius,
			private_int: private_int,
			protected_int: protected_int,
			public_int: public_int,
		}
	}
	fn get_celsius(&mut self) -> f64 {
		return self.temperature_in_celsius;
	}
	fn set_celsius(&mut self, temperature_in_celsius:f64) -> () {
		self.temperature_in_celsius = temperature_in_celsius;
	}
	fn get_kelvin(&mut self) -> f64 {
		return self.get_celsius() + Temperature_CELSIUS_TO_KELVIN;
	}
	fn set_kelvin(&mut self, k:f64) -> () {
		self.set_celsius(k - Temperature_CELSIUS_TO_KELVIN);
	}
	fn get_rankine(&mut self) -> f64 {
		return self.get_kelvin() * Temperature_KELVIN_TO_RANKINE;
	}
	fn set_rankine(&mut self, r:f64) -> () {
		self.set_kelvin(r / Temperature::ratio_rankine_over_kelvin());
	}
	fn get_fahrenheit(&mut self) -> f64 {
		return self.get_rankine() - Temperature_FAHRENHEIT_TO_RANKINE;
	}
	fn set_fahrenheit(&mut self, f:f64) -> () {
		self.set_rankine(f + Temperature_FAHRENHEIT_TO_RANKINE);
	}
}

struct Stack {
	stack:Vec<isize>,

}
impl Stack {
	fn new() -> Stack {
		let mut stack:Vec<isize> = Vec::new();
		Stack {
			stack: stack,
		}
	}
	fn push(&mut self, i:isize) -> () {
		self.stack.push(i);
	}
	fn pop(&mut self) -> isize {
		return self.stack.pop().unwrap();
	}
	fn peek(&mut self) -> isize {
		return *self.stack.peek().unwrap();
	}
	fn size(&mut self) -> usize {
		return self.stack.len();
	}
	pub fn class_size() -> usize {
		return Stack_CLASS_STACK.len();
	}
	fn set_stack(&mut self, i:usize, v:isize) -> () {
		if self.stack.len() > i {
			self.stack[i] = v;
		}
	}
	fn get_stack(&mut self, i:usize) -> isize {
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
		let mut dictionary:HashMap<String, String> = HashMap::new();
		Dictionary {
			dictionary: dictionary,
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
		let mut data:(String, Rank) = (name.to_string(), rank);
		let mut dict:Dictionary = d;
		NameAndRank {
			data: data,
			dict: dict,
			rank: rank,
		}
	}
	fn get(&mut self) -> (String, Rank) {
		return self.data.clone();
	}
	fn get_rank(&mut self) -> Rank {
		return self.rank;
	}
	fn to_string(&mut self) -> String {
		let mut result:&'static str = "";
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
		}
		return result.to_string() + &self.data.0;
	}
}

enum_str! {
enum Color {
	Red = 0,
	Green = 1,
	Blue = 2,
}
}

fn pass_color_function(c:Color) -> String {
	let mut result:&'static str = "";
	match c {
		Color::Red => {
			result = "red";
		}
		Color::Green => {
			result = "green";
		}
		Color::Blue => {
			result = "blue";
		}
	}
	return result.to_string();
}

fn return_color_function(i:isize) -> Color {
	let mut result:Color;
	match i {
		10 => {
			result = Color::Green;
		}
		20 => {
			result = Color::Blue;
		}
		_ => {
			result = Color::Red;
		}
	}
	return result;
}

fn main() {
	let mut t:Temperature = Temperature::new(0.0f64);

	t.set_fahrenheit(-40.0f64);
	println!("{}", format!("Celcius: {0}", t.get_celsius()));
	println!("{}", format!("Kelvin: {0}", t.get_kelvin()));
	println!("{}", format!("Fahrenheit: {0}", t.get_fahrenheit()));
	println!("{}", format!("Rankine: {0}", t.get_rankine()));
	println!("{}", format!("KELVIN_TO_RANKINE: {0}", Temperature_KELVIN_TO_RANKINE));
	println!("{}", format!("Rankine/Kelvin: {0}", Temperature::ratio_rankine_over_kelvin()));
	println!();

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
	let mut nar_tuple = nar.get();
	println!("{}", nar.to_string());

	let mut c:Color = Color::Red;
	if c == Color::Red {
		println!("RED");
	}

	c = Color::Blue;
	if c == Color::Red {
		println!("RED");
	} else if c == Color::Green {
		println!("GREEN");
	} else if c == Color::Blue {
		println!("BLUE");
	}

	println!("{}", pass_color_function(c));
	println!("{}", pass_color_function(Color::Green));
	println!("{}", return_color_function(10).name());
	println!("{}", return_color_function(5).name());
}

