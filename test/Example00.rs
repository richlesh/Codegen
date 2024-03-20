/******************************************************************************
 * This program tests basic type declarations.
 * 
 * Copyright © 2021 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
mod utils;
use num_enum::IntoPrimitive;
use num_enum::TryFromPrimitive;
use regex::Regex;
use regex::RegexBuilder;
use std::collections::HashMap;
use std::env;
use std::sync::atomic::AtomicBool;
use std::sync::atomic::AtomicI16;
use std::sync::atomic::AtomicI32;
use std::sync::atomic::AtomicI64;
use std::sync::atomic::AtomicIsize;
use std::sync::atomic::AtomicU32;
use std::sync::atomic::AtomicU8;
use std::sync::atomic::Ordering;

static GLOBAL_BOOL:AtomicBool = AtomicBool::new(false);
static GLOBAL_BYTE:AtomicU8 = AtomicU8::new(0);
static GLOBAL_SHORT:AtomicI16 = AtomicI16::new(0);
static GLOBAL_INT16:AtomicI16 = AtomicI16::new(0);
static GLOBAL_INT:AtomicIsize = AtomicIsize::new(0);
static GLOBAL_INT32:AtomicI32 = AtomicI32::new(0);
static GLOBAL_LONG:AtomicI64 = AtomicI64::new(0);
static GLOBAL_INT64:AtomicI64 = AtomicI64::new(0);
static GLOBAL_GET_BYTE:AtomicU8 = AtomicU8::new(0);
static GLOBAL_CODEPOINT:AtomicU32 = AtomicU32::new(0);
static Temperature_count:AtomicIsize = AtomicIsize::new(0);

const GLOBAL_BOOL_CONST:bool = false;
const GLOBAL_BYTE_CONST:u8 = 0x7F;
const GLOBAL_CHAR_CONST:char = 'a';
const GLOBAL_SHORT_CONST:i16 = 32767;
const GLOBAL_INT16_CONST:i16 = 0x7FFF;
const GLOBAL_INT_CONST:isize = 2147483647;
const GLOBAL_INT32_CONST:i32 = 0x7FFFFFFF;
const GLOBAL_LONG_CONST:i64 = 9223372036854775807_i64;
const GLOBAL_INT64_CONST:i64 = 0x7FFFFFFF;
const GLOBAL_DOUBLE_CONST:f64 = 3.141593;
const GLOBAL_STRING_CONST:&str = "Hello, World";
const GLOBAL_GET_BYTE_CONST:u8 = 65;
const GLOBAL_CODEPOINT_CONST:u32 = 65;

enum_str! {
enum Color {
	Red = 0,
	Green = 1,
	Blue = 2,
}
}

enum_str! {
enum Days {
	Mon = 1,
	Tue = 2,
	Wed = 3,
}
}

struct Temperature {
	temperature_in_celsius:f64,

}
impl Temperature {
	fn new(temp_in_celsius:f64) -> Temperature {
		Temperature::incr_count();
		Temperature {
			temperature_in_celsius: temp_in_celsius
		}
	}
	fn get_celsius(&self) -> f64 {
		return self.temperature_in_celsius;
	}
	fn get_fahrenheit(&self) -> f64 {
		return self.temperature_in_celsius * 9.0 / 5.0 + 32.0;
	}
	fn set_celsius(&mut self, c:f64) -> () {
		self.temperature_in_celsius = c;
	}
	fn set_fahrenheit(&mut self, f:f64) -> () {
		self.temperature_in_celsius = (f - 32.0) * 5.0 / 9.0;
	}
	pub fn get_count() -> isize {
		return Temperature_count.load(Ordering::Relaxed);
	}
	pub fn incr_count() -> () {
		Temperature_count.fetch_add(1, Ordering::Relaxed);
	}
}

#[allow(unused_variables)]

fn main() {
	let args: Vec<String> = env::args().collect();
	let mut local_bool:bool = true;
	let mut local_int:i32 = 0;
	let mut local_double:f64 = 1.23;
	let mut local_string:&str = "Hello";
	let const_int32:i32 = 326;
	let const_int64:i64 = 3261963_i64;
	let const_double:f64 = 3.1415926;
	let const_string:&str = "Goodbye";
	let mut bool_list:Vec<bool> = vec![true, false];
	let mut int_list:Vec<isize> = vec![1, 2, 3];
	let mut codepoint_list:Vec<u32> = vec![100, 200, 300];
	let mut string_list:Vec<String> = vec!["abc".to_string(), "def".to_string()];
	let mut int_map:HashMap<String, isize> = [
		("Hello".to_string(), 326),
		("Goodbye".to_string(), 623)
	].into();
	let two_tuple = (326, "Chao");
	let three_tuple = ("Hello".to_string(), 3.1415, 326);
	let reggie:Regex = RegexBuilder::new(r"^.*x$").case_insensitive(true).build().unwrap();
	let c:Color = Color::Red;
	let t:Temperature = Temperature::new(0.0);
	println!("Temperature Count: {}", Temperature::get_count());
	let int_2d_list:Vec<Vec<isize>> = Vec::new();
	let map_list:Vec<HashMap<String, Color>> = Vec::new();
	let tuple_list:Vec<(String, isize, f64)> = Vec::new();
	let list_map:HashMap<String, Vec<isize>> = HashMap::new();
	let map_map:HashMap<String, HashMap<String, f64>> = HashMap::new();
	let tuple_map:HashMap<String, (String, isize)> = HashMap::new();
	let list_tuple = (326, int_list.clone());
	let map_tuple = (326, int_map.clone());
	let tuple_tuple = (326, two_tuple.clone());
	let fancy_tuple = (int_list.clone(), string_list.clone(), int_map.clone(), ("Goodbye".to_string(), 1963, 3.1415926));

	println!("localBool: {}", local_bool);
	local_bool = false;
	println!("localBool: {}", local_bool);
	println!("localInt: {}", local_int);
	local_int = 0x7FFFFFFF;
	println!("localInt: {}", local_int);
	println!("localDouble: {}", local_double);
	local_double = 4.56;
	println!("localDouble: {}", local_double);
	println!("localString: {}", local_string);
	local_string = "Goodbye";
	println!("localString: {}", local_string);
	local_int = -0x7FFFFFFF;
	println!("localInt: {}", local_int);
	local_int = -0x80000000;
	println!("localInt: {}", local_int);
	local_int = !(-0x80000000);
	println!("localInt: {}", local_int);
	local_int = -0x1;
	println!("localInt: {}", local_int);
	local_int = -0x1;
	println!("localInt: {}", local_int);

	local_bool = false;
	println!("localBool: {}", local_bool);
	local_double = 3.14;
	println!("localDouble: {}", local_double);
	local_string = "Aloha";
	println!("localString: {}", local_string);
	println!("constInt32: {}", const_int32);
	println!("constInt64: {}", const_int64);
	println!("constDouble: {}", const_double);
	println!("constString: {}", const_string);

	println!("boolList size: {}", bool_list.len());
	bool_list.push(false);
	bool_list.push(true);
	println!("boolList size: {}", bool_list.len());
	println!("boolList: {}", list_to_string!(bool_list));

	println!("intList size: {}", int_list.len());
	int_list.push(4);
	int_list.push(5);
	int_list.push(6);
	println!("intList size: {}", int_list.len());
	println!("intList: {}", list_to_string!(int_list));

	println!("codepointList size: {}", codepoint_list.len());
	codepoint_list.push('1' as u32);
	codepoint_list.push('2' as u32);
	codepoint_list.push('3' as u32);
	println!("codepointList size: {}", codepoint_list.len());
	println!("codepointList: {}", list_to_string!(codepoint_list));

	println!("stringList size: {}", string_list.len());
	string_list.push(String::from("ghi"));
	println!("stringList size: {}", string_list.len());
	println!("stringList: {}", list_to_string!(string_list));

	println!("intMap size: {}", int_map.len());
	int_map.insert("red".to_string(), 1);
	int_map.insert("blue".to_string(), 2);
	int_map.insert("blue".to_string(), 3);
	println!("intMap size: {}", int_map.len());
	println!("intMap: {}", map_to_string!(int_map));

	println!("{}", tuple_to_string!(two_tuple));
	println!("{}", tuple_to_string!(three_tuple));
	println!("{}", tuple_to_string!(list_tuple));
	println!("{}", tuple_to_string!(map_tuple));
	println!("{}", tuple_to_string!(tuple_tuple));

	println!("{}", tuple_to_string!(fancy_tuple));

}

