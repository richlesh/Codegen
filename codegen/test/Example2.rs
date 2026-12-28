/******************************************************************************
 * This program tests maps.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
extern crate lazy_static;
#[macro_use]
mod utils;
use std::collections::HashMap;
use std::env;

lazy_static! {
	static ref GLOBAL_STRING_MAP:HashMap<String, String> = [
	("first".to_string(), "ABC".to_string()),
	("second".to_string(), "DEF".to_string()),
	("third".to_string(), "GHI".to_string())
].into();
	static ref CONST_GLOBAL_INT32_MAP:HashMap<isize, String> = [
	(1, "first".to_string()),
	(2, "second".to_string()),
	(3, "third".to_string())
].into();
	static ref GLOBAL_BOOL_MAP:HashMap<String, bool> = [
	("true".to_string(), true),
	("false".to_string(), false)
].into();
	static ref CONST_GLOBAL_INT64_MAP:HashMap<String, i64> = [
	("small".to_string(), 1111_i64),
	("medium".to_string(), 22222222_i64),
	("large".to_string(), 333333333333_i64)
].into();
	static ref CONST_GLOBAL_DOUBLE_MAP:HashMap<String, f64> = [
	("pi".to_string(), 3.1415926535f64),
	("e".to_string(), 2.7182818284f64),
	("root2".to_string(), 1.4142135623f64),
	("phi".to_string(), 1.6180339887f64),
	("ln2".to_string(), 0.6931471805f64)
].into();
}

fn bubba_map_func(x:isize) -> HashMap<isize, String> {
	let mut map:HashMap<isize, String> = HashMap::new();
	let mut s:String = "X".to_string();
	{
		let mut i:isize = 1;
		while i <= x {
			map.insert(i, s);
			s = String::from("X");
			i += 1;
		}
	}
	return map;
}

fn bubba_pass_map_func(map:&HashMap<String, f64>) -> usize {
	return map.len();
}

fn bubba_pass_map_func2(map:&mut HashMap<String, f64>) -> () {
	let keys:Vec<String> = map.keys().cloned().collect();
	for s in keys.iter() {
		let y:f64 = map.get(s.as_str()).unwrap() * 2.0f64;
		map.insert(s.to_string(), y);
	}
}

fn bubba_pass_map_func3(map:&HashMap<String, f64>) -> HashMap<String, f64> {
	let mut new_map:HashMap<String, f64> = HashMap::new();
	let keys:Vec<String> = map.keys().cloned().collect();
	for s in keys.iter() {
		let y:f64 = map.get(s.as_str()).unwrap() * 3.0f64;
		new_map.insert(s.to_string(), y);
	}
	return new_map;
}

// This is main

fn main() {
	let args: Vec<String> = env::args().collect();
	let int_map:HashMap<isize, String> = HashMap::new();
	let mut double_map:HashMap<String, f64> = [
		("threepointone".to_string(), 3.1f64),
		("threepointtwo".to_string(), 3.2f64),
		("threepointthree".to_string(), 3.3f64)
	].into();
	let const_int64_map:HashMap<String, i64> = [
		("ten".to_string(), 10_i64),
		("twenty".to_string(), 20_i64),
		("thirty".to_string(), 30_i64)
	].into();
	let int32_map:HashMap<i32, String> = [
		(10, "ten".to_string()),
		(9, "nine".to_string()),
		(8, "eight".to_string())
	].into();
	let int16_map:HashMap<String, isize> = [
		("one".to_string(), 1),
		("two".to_string(), 2),
		("three".to_string(), 3)
	].into();

	let mut keys:Vec<String> = GLOBAL_STRING_MAP.keys().cloned().collect();
	println!("globalStringMap size: {}", keys.len());
	println!("globalStringMap keys: {}", list_to_string!(keys));
	for x in GLOBAL_STRING_MAP.keys().cloned() {
		println!("{} => {}", x, GLOBAL_STRING_MAP.get(&x).unwrap());
	}
	println!("");

	let mut keys2:Vec<isize> = CONST_GLOBAL_INT32_MAP.keys().cloned().collect();
	println!("constGlobalInt32Map size: {}", CONST_GLOBAL_INT32_MAP.len());
	println!("constGlobalInt32Map key size: {}", keys2.len());
	println!("constGlobalInt32Map keys: {}", list_to_string!(keys2));
	for x in CONST_GLOBAL_INT32_MAP.keys().cloned() {
		println!("{} => {}", x, CONST_GLOBAL_INT32_MAP.get(&x).unwrap());
	}
	println!("");

	println!("globalBoolMap size: {}", GLOBAL_BOOL_MAP.len());
	for x in GLOBAL_BOOL_MAP.keys().cloned() {
		println!("{} => {}", x, GLOBAL_BOOL_MAP.get(&x).unwrap());
	}
	println!("");

	println!("constGlobalInt64Map size: {}", CONST_GLOBAL_INT64_MAP.len());
	for x in CONST_GLOBAL_INT64_MAP.keys().cloned() {
		println!("{} => {}", x, CONST_GLOBAL_INT64_MAP.get(&x).unwrap());
	}
	println!("");

	println!("constGlobalDoubleMap size: {}", CONST_GLOBAL_DOUBLE_MAP.len());
	for x in CONST_GLOBAL_DOUBLE_MAP.keys().cloned() {
		println!("{} => {}", x, CONST_GLOBAL_DOUBLE_MAP.get(&x).unwrap());
	}
	println!("");

	println!("intMap size: {}", int_map.len());
	println!("{}", map_to_string!(int_map));

	println!("doubleMap size: {}", double_map.len());
	println!("{}", map_to_string!(double_map));

	println!("constInt64Map size: {}", const_int64_map.len());
	println!("{}", map_to_string!(const_int64_map));

	println!("int32Map size: {}", int32_map.len());
	println!("{}", map_to_string!(int32_map));

	println!("int16Map size: {}", int16_map.len());
	println!("{}", map_to_string!(int16_map));

	let mut double_map2:HashMap<String, f64> = double_map.clone();
	println!("doubleMap2 size: {}", double_map2.len());
	println!("{}", map_to_string!(double_map2));

	print!("Double everything: ");
	keys = double_map2.keys().cloned().collect();
	for x in keys.iter() {
		let mut y:f64 = double_map2.get(x.as_str()).unwrap() * 2.0f64;
		double_map2.insert(x.to_string(), y);
	}
	println!("{}", map_to_string!(double_map2));
	println!("Original: {}", map_to_string!(double_map));
	println!("");

	println!("Before isEmpty: {}", double_map2.is_empty());
	double_map2.clear();
	println!("After isEmpty: {}", double_map2.is_empty());

	println!("bubbaMapFunc(5)");
	let mut bubba_map:HashMap<isize, String> = bubba_map_func(5);
	println!("{}", map_to_string!(bubba_map));

	println!("bubbaPassMapFunc");
	double_map = CONST_GLOBAL_DOUBLE_MAP.clone();
	println!("{}", bubba_pass_map_func(&double_map));

	println!("bubbaPassMapFunc2");
	double_map = CONST_GLOBAL_DOUBLE_MAP.clone();
	bubba_pass_map_func2(&mut double_map);
	let mut size:usize = double_map.len();
	println!("{}", map_to_string!(double_map));
	size = double_map2.len();
	println!("{}", map_to_string!(double_map2));

	println!("bubbaPassMapFunc3");
	double_map = CONST_GLOBAL_DOUBLE_MAP.clone();
	double_map2 = bubba_pass_map_func3(&double_map);
	size = double_map.len();
	println!("doubleMap size: {}", size);
	println!("{}", map_to_string!(double_map));
	size = double_map2.len();
	println!("doubleMap2 size: {}", size);
	println!("{}", map_to_string!(double_map2));

	println!("Remove pi");
	double_map2.remove("pi");
	println!("{}", map_to_string!(double_map2));
	println!("Remove e");
	double_map2.remove("e");
	println!("{}", map_to_string!(double_map2));
	println!("Remove bubba");
	double_map2.remove("bubba");
	println!("{}", map_to_string!(double_map2));

	keys = double_map2.keys().cloned().collect();
	println!("{}", list_to_string!(keys));
	keys = double_map2.keys().cloned().collect();
	println!("{}", list_to_string!(keys));
}

