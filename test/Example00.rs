/******************************************************************************
 * This program tests basic type declarations.
 * 
 * Copyright © 2021 Richard Lesh.  All rights reserved.
 *****************************************************************************/

mod utils;
use regex::Regex;
use regex::RegexBuilder;
use std::collections::HashMap;
use std::env;

static mut GLOBAL_BOOL:bool = false;
static mut GLOBAL_BYTE:u8 = 0;
static mut GLOBAL_CHAR:char = '\0';
static mut GLOBAL_SHORT:i16 = 0;
static mut GLOBAL_INT16:i16 = 0;
static mut GLOBAL_INT:isize = 0;
static mut GLOBAL_INT32:i32 = 0;
static mut GLOBAL_LONG:i64 = 0;
static mut GLOBAL_INT64:i64 = 0;
static mut GLOBAL_DOUBLE:f64 = 0.0;
static mut GLOBAL_STRING:&str = "";
static mut GLOBAL_GET_BYTE:u8 = 0;
static mut GLOBAL_CODEPOINT:i32 = 0;
static GLOBAL_BOOL_CONST:bool = false;
static GLOBAL_BYTE_CONST:u8 = 0x7F;
static GLOBAL_CHAR_CONST:char = 'a';
static GLOBAL_SHORT_CONST:i16 = 32767;
static GLOBAL_INT16_CONST:i16 = 0x7FFF;
static GLOBAL_INT_CONST:isize = 2147483647;
static GLOBAL_INT32_CONST:i32 = 0x7FFFFFFF;
static GLOBAL_LONG_CONST:i64 = 9223372036854775807_i64;
static GLOBAL_INT64_CONST:i64 = 0x7FFFFFFF;
static GLOBAL_DOUBLE_CONST:f64 = 3.141593f64;
static GLOBAL_STRING_CONST:&str = "Hello, World";
static GLOBAL_GET_BYTE_CONST:u8 = 65;
static GLOBAL_CODEPOINT_CONST:i32 = 65;

enum Color {
	Red,
	Green,
	Blue
}

enum Days {
	Mon = 1,
	Tue = 2,
	Wed = 3
}

struct Temperature {
	temperature_in_celsius:f64,

}
impl Temperature {
	fn new(temp_in_celsius:f64) -> Temperature {
		Temperature::incr_count();
		return Temperature{temperature_in_celsius: temp_in_celsius};
	}
	fn get_celsius(&self) -> f64 {
		return self.temperature_in_celsius;
	}
	fn get_fahrenheit(&self) -> f64 {
		return self.temperature_in_celsius * 9.0f64 / 5.0f64 + 32.0f64;
	}
	fn set_celsius(&mut self, c:f64) -> () {
		self.temperature_in_celsius = c;
	}
	fn set_fahrenheit(&mut self, f:f64) -> () {
		self.temperature_in_celsius = (f - 32.0f64) * 5.0f64 / 9.0f64;
	}
	pub fn get_count() -> isize {
		return Temperature_count;
	}
	pub fn incr_count() -> () {
		Temperature_count = Temperature_count + 1;
	}
}
static mut Temperature_count:isize = 0;

#[allow(dead_code)]

fn main() {
	let args: Vec<String> = env::args().collect();
	let mut local_bool:bool = true;
	let mut local_int:i32 = 0;
	let mut local_double:f64 = 1.23f64;
	let mut local_string:&str = "Hello";
	let mut local_exception:utils::CustomError;
	let const_int32:i32 = 326;
	let const_int64:i64 = 3261963_i64;
	let const_double:f64 = 3.1415926f64;
	let const_string:&str = "Goodbye";
	let mut bool_list:Vec<bool> = Vec::new();
	let mut int_list:Vec<isize> = Vec::new();
	let mut codepoint_list:Vec<i32> = Vec::new();
	let mut exception_list:Vec<utils::CustomError> = Vec::new();
	let mut int_map:HashMap<String, isize> = HashMap::new();
	let mut exception_map:HashMap<String, utils::CustomError> = HashMap::new();
	let mut two_tuple:(isize, String);
	let mut three_tuple:(String, f64, utils::CustomError);
	let mut reggie:Regex = RegexBuilder::new(r"^.*x$").case_insensitive(true).build().unwrap();
	let mut c:Color = Color::Red;
	let mut t:Temperature = Temperature::new(0.0f64);
	println!("Temperature Count: {}", Temperature::get_count());
	let mut int_2d_list:Vec<Vec<isize>> = Vec::new();
	let mut map_list:Vec<HashMap<String, Color>> = Vec::new();
	let mut tuple_list:Vec<(String, isize, f64)> = Vec::new();
	let mut list_map:HashMap<String, Vec<isize>> = HashMap::new();
	let mut map_map:HashMap<String, HashMap<String, f64>> = HashMap::new();
	let mut tuple_map:HashMap<String, (String, isize)> = HashMap::new();
	let mut fancy_tuple:(Vec<isize>, HashMap<String, Temperature>, (String, isize, f64));

	local_int = 0x7FFFFFFF;
	println!("localInt: {}", local_int);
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
	local_double = 3.14f64;
	println!("localDouble: {}", local_double);
	local_string = "Aloha";
	println!("localString: {}", local_string);
	println!("constInt32: {}", const_int32);
	println!("constInt64: {}", const_int64);
	println!("constDouble: {}", const_double);
	println!("constString: {}", const_string);
	println!("boolList: {}", bool_list.len());
	println!("intList: {}", int_list.len());
	println!("codepointList: {}", codepoint_list.len());
	println!("exceptionList: {}", exception_list.len());
	println!("intMap: {}", int_map.len());
	println!("exceptionMap: {}", exception_map.len());
}

