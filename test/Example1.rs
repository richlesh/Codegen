/******************************************************************************
 * This program tests lists.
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

lazy_static! {
	static ref globalStringList:Vec<String> = vec!["ABC".to_string(), "DEF".to_string(), "GHI".to_string()];
	static ref constGlobalInt16List:Vec<i16> = vec![1, 2, 3];
	static ref globalBoolList:Vec<bool> = vec![true, false];
	static ref constGlobalInt64List:Vec<i64> = vec![1, 2, 3];
	static ref constGlobalDoubleList:Vec<f64> = vec![1.1f64, 2.2f64, 3.3f64, 4.4f64];
}

fn bubbaListFunc(x:isize) -> Vec<isize> {
	let mut list:Vec<isize> = Vec::new();
	{
		let mut i:isize = 1;
		while i <= x {
			list.push(i);
			i += 1;
		}
	}
	return list;
}

fn bubbaPassListFunc(list:&Vec<f64>) -> usize {
	return list.len();
}

fn bubbaPassListFunc2(list:&mut Vec<f64>) -> () {
	const size:usize = list.len();
	{
		let mut x:usize = 0;
		while x < size {
			list[x] *= 2.0f64;
			x += 1;
		}
	}
}

fn bubbaPassListFunc3(list:&Vec<f64>) -> Vec<f64> {
	const size:usize = list.len();
	let mut newList:Vec<f64> = vec![0f64; size];
	{
		let mut x:usize = 0;
		while x < size {
			newList[x] = list[x] * 3.0f64;
			x += 1;
		}
	}
	return newList;
}

fn recursiveFunc(list:&Vec<isize>, which:usize) -> () {
	const size:usize = list.len();
	if which < size {
		println!("{}", list[which]);
		recursiveFunc(list, which + 1);
	}
}

fn bubbaTestMacros(doubleList:&mut Vec<f64>) -> () {
	println!("{}", list_to_string!(doubleList));
	println!("Contains 1.1: {}", doubleList.contains(&1.1f64));
	println!("Contains 2.2: {}", doubleList.contains(&2.2f64));

	println!("Push/Pop");
	println!("Before isEmpty: {}", doubleList.is_empty());
	println!("First: {}", doubleList.first().unwrap());
	println!("Last: {}", doubleList.last().unwrap());
	doubleList.clear();
	println!("After isEmpty: {}", doubleList.is_empty());

	{
		let mut x:f64 = 0.0f64;
		while x < 10.0f64 {
			doubleList.push(x);
			x += 1.0;
		}
	}
	let mut size:usize = doubleList.len();
	println!("{}", list_to_string!(doubleList));
	{
		let mut i_:usize = 0;
		while i_ < size {
			print!(" {}", doubleList.pop().unwrap());
			i_ += 1;
		}
	}
	println!("");

	println!("Shift/Unshift");
	doubleList.clear();
	{
		let mut x:f64 = 0.0f64;
		while x < 10.0f64 {
			doubleList.insert(0,x);
			x += 1.0;
		}
	}
	size = doubleList.len();
	println!("{}", list_to_string!(doubleList));
	{
		let mut i_:usize = 0;
		while i_ < size {
			print!(" {}", doubleList.remove(0));
			i_ += 1;
		}
	}
	println!("");

}

// This is main

fn main() {
	let mut intList:Vec<isize> = vec![0; 5];
	let mut doubleList:Vec<f64> = vec![3.1f64, 3.2f64, 3.3f64];
	let mut constInt64List:Vec<i64> = vec![10, 11, 12];
	let mut int32List:Vec<i32> = vec![10, 9, 8];
	let mut int16List:Vec<i16> = vec![1, 2, 3];

	println!("globalStringList size: {}", globalStringList.len());
	for x in globalStringList.iter() {
		print!(" {}", x);
	}
	println!("");

	println!("constGlobalInt16List size: {}", constGlobalInt16List.len());
	for x in constGlobalInt16List.iter() {
		print!(" {}", x);
	}
	println!("");

	println!("globalBoolList size: {}", globalBoolList.len());
	for x in globalBoolList.iter() {
		print!(" {}", x);
	}
	println!("");

	println!("constGlobalInt64List size: {}", constGlobalInt64List.len());
	for x in constGlobalInt64List.iter() {
		print!(" {}", x);
	}
	println!("");

	println!("intList size: {}", intList.len());
	println!("{}", list_to_string!(intList));

	println!("doubleList size: {}", doubleList.len());
	println!("{}", list_to_string!(doubleList));

	println!("constInt64List size: {}", constInt64List.len());
	println!("{}", list_to_string!(constInt64List));

	println!("int32List size: {}", int32List.len());
	println!("{}", list_to_string!(int32List));

	println!("int16List size: {}", int16List.len());
	println!("{}", list_to_string!(int16List));

	let mut doubleList2:Vec<f64> = vec![1.1f64, 2.2f64, 3.3f64];
	doubleList = doubleList2;
	println!("doubleList size: {}", doubleList.len());
	println!("{}", list_to_string!(doubleList));
	println!("");

	println!("Double everything");
	{
		let mut x:usize = 0;
		while x < doubleList.len() {
			doubleList[x] *= 2.0f64;
			x += 1;
		}
	}
	println!("{}", list_to_string!(doubleList));
	println!("");

	println!("Contains 1.1: {}", doubleList.contains(&1.1f64));
	println!("Contains 2.2: {}", doubleList.contains(&2.2f64));

	println!("Push/Pop");
	println!("Before isEmpty: {}", doubleList.is_empty());
	println!("First: {}", doubleList.first().unwrap());
	println!("Last: {}", doubleList.last().unwrap());
	doubleList.clear();
	println!("After isEmpty: {}", doubleList.is_empty());

	{
		let mut x:f64 = 0.0f64;
		while x < 10.0f64 {
			doubleList.push(x);
			x += 1.0;
		}
	}
	let mut size:usize = doubleList.len();
	println!("{}", list_to_string!(doubleList));
	{
		let mut i_:usize = 0;
		while i_ < size {
			print!(" {}", doubleList.pop().unwrap());
			i_ += 1;
		}
	}
	println!("");

	println!("Shift/Unshift");
	doubleList.clear();
	{
		let mut x:f64 = 0.0f64;
		while x < 10.0f64 {
			doubleList.insert(0,x);
			x += 1.0;
		}
	}
	size = doubleList.len();
	println!("{}", list_to_string!(doubleList));
	{
		let mut i_:usize = 0;
		while i_ < size {
			print!(" {}", doubleList.remove(0));
			i_ += 1;
		}
	}
	println!("");

	println!("Typecast list");
	int32List = vec![1, 4, 9];
	println!("int32List size: {}", int32List.len());
	println!("{}", list_to_string!(int32List));

	println!("bubbaListFunc(5)");
	let mut bubbaList:Vec<isize> = bubbaListFunc(5);
	println!("{}", list_to_string!(bubbaList));

	recursiveFunc(&bubbaList, 0);

	println!("bubbaPassListFunc");
	doubleList = constGlobalDoubleList.clone();
	println!("{}", bubbaPassListFunc(&doubleList));

	println!("bubbaPassListFunc2");
	doubleList = constGlobalDoubleList.clone();
	bubbaPassListFunc2(&mut doubleList);
	size = doubleList.len();
	println!("{}", list_to_string!(doubleList));

	println!("bubbaPassListFunc3");
	doubleList = constGlobalDoubleList.clone();
	doubleList2 = bubbaPassListFunc3(&doubleList);
	size = doubleList.len();
	println!("{}", list_to_string!(doubleList));
	size = doubleList2.len();
	println!("{}", list_to_string!(doubleList2));

	println!("bubbaTestMacros");
	let mut macroList:Vec<f64> = vec![1.0f64, 1.1f64, 2.0f64, 3.0f64];
	bubbaTestMacros(&mut macroList);
	println!("{}", list_to_string!(macroList));
}

