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
	static ref globalStringMap:HashMap<String, String> = [
	("first".to_string(), "ABC".to_string()),
	("second".to_string(), "DEF".to_string()),
	("third".to_string(), "GHI".to_string())
].into();
	static ref constGlobalInt32Map:HashMap<isize, String> = [
	(1, "first".to_string()),
	(2, "second".to_string()),
	(3, "third".to_string())
].into();
	static ref globalBoolMap:HashMap<String, bool> = [
	("true".to_string(), true),
	("false".to_string(), false)
].into();
	static ref constGlobalInt64Map:HashMap<String, i64> = [
	("small".to_string(), 1111_i64),
	("medium".to_string(), 22222222_i64),
	("large".to_string(), 333333333333_i64)
].into();
	static ref constGlobalDoubleMap:HashMap<String, f64> = [
	("pi".to_string(), 3.1415926535f64),
	("e".to_string(), 2.7182818284f64),
	("root2".to_string(), 1.4142135623f64),
	("phi".to_string(), 1.6180339887f64),
	("ln2".to_string(), 0.6931471805f64)
].into();
}

fn bubbaMapFunc(x:isize) -> HashMap<isize, String> {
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

fn bubbaPassMapFunc(map:&HashMap<String, f64>) -> usize {
	return map.len();
}

fn bubbaPassMapFunc2(map:&mut HashMap<String, f64>) -> () {
	let keys:Vec<String> = map.keys().cloned().collect();
	for s in keys.iter() {
		const y:f64 = map.get(s.as_str()).unwrap() * 2.0f64;
		map.insert(s.to_string(), y);
	}
}

fn bubbaPassMapFunc3(map:&HashMap<String, f64>) -> HashMap<String, f64> {
	let mut newMap:HashMap<String, f64> = HashMap::new();
	let keys:Vec<String> = map.keys().cloned().collect();
	for s in keys.iter() {
		const y:f64 = map.get(s.as_str()).unwrap() * 3.0f64;
		newMap.insert(s.to_string(), y);
	}
	return newMap;
}

// This is main

fn main() {
	let args: Vec<String> = env::args().collect();
	let intMap:HashMap<isize, String> = HashMap::new();
	let mut doubleMap:HashMap<String, f64> = [
		("threepointone".to_string(), 3.1f64),
		("threepointtwo".to_string(), 3.2f64),
		("threepointthree".to_string(), 3.3f64)
	].into();
	let constInt64Map:HashMap<String, i64> = [
		("ten".to_string(), 10_i64),
		("twenty".to_string(), 20_i64),
		("thirty".to_string(), 30_i64)
	].into();
	let int32Map:HashMap<i32, String> = [
		(10, "ten".to_string()),
		(9, "nine".to_string()),
		(8, "eight".to_string())
	].into();
	let int16Map:HashMap<String, isize> = [
		("one".to_string(), 1),
		("two".to_string(), 2),
		("three".to_string(), 3)
	].into();

	let mut keys:Vec<String> = globalStringMap.keys().cloned().collect();
	println!("globalStringMap size: {}", keys.len());
	println!("globalStringMap keys: {}", list_to_string!(keys));
	for x in globalStringMap.keys().cloned() {
		println!("{} => {}", x, globalStringMap.get(&x).unwrap());
	}
	println!("");

	let mut keys2:Vec<isize> = constGlobalInt32Map.keys().cloned().collect();
	println!("constGlobalInt32Map size: {}", constGlobalInt32Map.len());
	println!("constGlobalInt32Map key size: {}", keys2.len());
	println!("constGlobalInt32Map keys: {}", list_to_string!(keys2));
	for x in constGlobalInt32Map.keys().cloned() {
		println!("{} => {}", x, constGlobalInt32Map.get(&x).unwrap());
	}
	println!("");

	println!("globalBoolMap size: {}", globalBoolMap.len());
	for x in globalBoolMap.keys().cloned() {
		println!("{} => {}", x, globalBoolMap.get(&x).unwrap());
	}
	println!("");

	println!("constGlobalInt64Map size: {}", constGlobalInt64Map.len());
	for x in constGlobalInt64Map.keys().cloned() {
		println!("{} => {}", x, constGlobalInt64Map.get(&x).unwrap());
	}
	println!("");

	println!("constGlobalDoubleMap size: {}", constGlobalDoubleMap.len());
	for x in constGlobalDoubleMap.keys().cloned() {
		println!("{} => {}", x, constGlobalDoubleMap.get(&x).unwrap());
	}
	println!("");

	println!("intMap size: {}", intMap.len());
	println!("{}", map_to_string!(intMap));

	println!("doubleMap size: {}", doubleMap.len());
	println!("{}", map_to_string!(doubleMap));

	println!("constInt64Map size: {}", constInt64Map.len());
	println!("{}", map_to_string!(constInt64Map));

	println!("int32Map size: {}", int32Map.len());
	println!("{}", map_to_string!(int32Map));

	println!("int16Map size: {}", int16Map.len());
	println!("{}", map_to_string!(int16Map));

	let mut doubleMap2:HashMap<String, f64> = doubleMap.clone();
	println!("doubleMap2 size: {}", doubleMap2.len());
	println!("{}", map_to_string!(doubleMap2));

	print!("Double everything: ");
	keys = doubleMap2.keys().cloned().collect();
	for x in keys.iter() {
		let mut y:f64 = doubleMap2.get(x.as_str()).unwrap() * 2.0f64;
		doubleMap2.insert(x.to_string(), y);
	}
	println!("{}", map_to_string!(doubleMap2));
	println!("Original: {}", map_to_string!(doubleMap));
	println!("");

	println!("Before isEmpty: {}", doubleMap2.is_empty());
	doubleMap2.clear();
	println!("After isEmpty: {}", doubleMap2.is_empty());

	println!("bubbaMapFunc(5)");
	let mut bubbaMap:HashMap<isize, String> = bubbaMapFunc(5);
	println!("{}", map_to_string!(bubbaMap));

	println!("bubbaPassMapFunc");
	doubleMap = constGlobalDoubleMap.clone();
	println!("{}", bubbaPassMapFunc(&doubleMap));

	println!("bubbaPassMapFunc2");
	doubleMap = constGlobalDoubleMap.clone();
	bubbaPassMapFunc2(&mut doubleMap);
	let mut size:usize = doubleMap.len();
	println!("{}", map_to_string!(doubleMap));
	size = doubleMap2.len();
	println!("{}", map_to_string!(doubleMap2));

	println!("bubbaPassMapFunc3");
	doubleMap = constGlobalDoubleMap.clone();
	doubleMap2 = bubbaPassMapFunc3(&doubleMap);
	size = doubleMap.len();
	println!("doubleMap size: {}", size);
	println!("{}", map_to_string!(doubleMap));
	size = doubleMap2.len();
	println!("doubleMap2 size: {}", size);
	println!("{}", map_to_string!(doubleMap2));

	println!("Remove pi");
	doubleMap2.remove("pi");
	println!("{}", map_to_string!(doubleMap2));
	println!("Remove e");
	doubleMap2.remove("e");
	println!("{}", map_to_string!(doubleMap2));
	println!("Remove bubba");
	doubleMap2.remove("bubba");
	println!("{}", map_to_string!(doubleMap2));

	keys = doubleMap2.keys().cloned().collect();
	println!("{}", list_to_string!(keys));
	keys = doubleMap2.keys().cloned().collect();
	println!("{}", list_to_string!(keys));
}

