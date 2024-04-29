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
	static ref GLOBAL_STRING_LIST:Vec<String> = vec!["ABC".to_string(), "DEF".to_string(), "GHI".to_string()];
	static ref CONST_GLOBAL_INT16_LIST:Vec<i16> = vec![1, 2, 3];
	static ref GLOBAL_BOOL_LIST:Vec<bool> = vec![true, false];
	static ref CONST_GLOBAL_INT64_LIST:Vec<i64> = vec![1, 2, 3];
	static ref CONST_GLOBAL_DOUBLE_LIST:Vec<f64> = vec![1.1f64, 2.2f64, 3.3f64, 4.4f64];
}

fn bubba_list_func(x:isize) -> Vec<isize> {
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

fn bubba_pass_list_func(list:&Vec<f64>) -> usize {
	return list.len();
}

fn bubba_pass_list_func2(list:&mut Vec<f64>) -> () {
	let size:usize = list.len();
	{
		let mut x:usize = 0;
		while x < size {
			list[x] *= 2.0f64;
			x += 1;
		}
	}
}

fn bubba_pass_list_func3(list:&Vec<f64>) -> Vec<f64> {
	let size:usize = list.len();
	let mut new_list:Vec<f64> = vec![0f64; size];
	{
		let mut x:usize = 0;
		while x < size {
			new_list[x] = list[x] * 3.0f64;
			x += 1;
		}
	}
	return new_list;
}

fn recursive_func(list:&Vec<isize>, which:usize) -> () {
	let size:usize = list.len();
	if which < size {
		println!("{}", list[which]);
		recursive_func(list, which + 1);
	}
}

fn bubba_test_macros(double_list:&mut Vec<f64>) -> () {
	println!("{}", list_to_string!(double_list));
	println!("Contains 1.1: {}", double_list.contains(&1.1f64));
	println!("Contains 2.2: {}", double_list.contains(&2.2f64));

	println!("Push/Pop");
	println!("Before isEmpty: {}", double_list.is_empty());
	println!("First: {}", double_list.first().unwrap());
	println!("Last: {}", double_list.last().unwrap());
	double_list.clear();
	println!("After isEmpty: {}", double_list.is_empty());

	{
		let mut x:f64 = 0.0f64;
		while x < 10.0f64 {
			double_list.push(x);
			x += 1.0;
		}
	}
	let mut size:usize = double_list.len();
	println!("{}", list_to_string!(double_list));
	{
		let mut _i:usize = 0;
		while _i < size {
			print!(" {}", double_list.pop().unwrap());
			_i += 1;
		}
	}
	println!("");

	println!("Shift/Unshift");
	double_list.clear();
	{
		let mut x:f64 = 0.0f64;
		while x < 10.0f64 {
			double_list.insert(0,x);
			x += 1.0;
		}
	}
	size = double_list.len();
	println!("{}", list_to_string!(double_list));
	{
		let mut _i:usize = 0;
		while _i < size {
			print!(" {}", double_list.remove(0));
			_i += 1;
		}
	}
	println!("");

}

// This is main

fn main() {
	let mut int_list:Vec<isize> = vec![0; 5];
	let mut double_list:Vec<f64> = vec![3.1f64, 3.2f64, 3.3f64];
	let mut const_int64_list:Vec<i64> = vec![10, 11, 12];
	let mut int32_list:Vec<i32> = vec![10, 9, 8];
	let mut int16_list:Vec<i16> = vec![1, 2, 3];

	println!("globalStringList size: {}", GLOBAL_STRING_LIST.len());
	for x in GLOBAL_STRING_LIST.iter() {
		print!(" {}", x);
	}
	println!("");

	println!("constGlobalInt16List size: {}", CONST_GLOBAL_INT16_LIST.len());
	for x in CONST_GLOBAL_INT16_LIST.iter() {
		print!(" {}", x);
	}
	println!("");

	println!("globalBoolList size: {}", GLOBAL_BOOL_LIST.len());
	for x in GLOBAL_BOOL_LIST.iter() {
		print!(" {}", x);
	}
	println!("");

	println!("constGlobalInt64List size: {}", CONST_GLOBAL_INT64_LIST.len());
	for x in CONST_GLOBAL_INT64_LIST.iter() {
		print!(" {}", x);
	}
	println!("");

	println!("intList size: {}", int_list.len());
	println!("{}", list_to_string!(int_list));

	println!("doubleList size: {}", double_list.len());
	println!("{}", list_to_string!(double_list));

	println!("constInt64List size: {}", const_int64_list.len());
	println!("{}", list_to_string!(const_int64_list));

	println!("int32List size: {}", int32_list.len());
	println!("{}", list_to_string!(int32_list));

	println!("int16List size: {}", int16_list.len());
	println!("{}", list_to_string!(int16_list));

	let mut double_list2:Vec<f64> = vec![1.1f64, 2.2f64, 3.3f64];
	double_list = double_list2;
	println!("doubleList size: {}", double_list.len());
	println!("{}", list_to_string!(double_list));
	println!("");

	println!("Double everything");
	{
		let mut x:usize = 0;
		while x < double_list.len() {
			double_list[x] *= 2.0f64;
			x += 1;
		}
	}
	println!("{}", list_to_string!(double_list));
	println!("");

	println!("Contains 1.1: {}", double_list.contains(&1.1f64));
	println!("Contains 2.2: {}", double_list.contains(&2.2f64));

	println!("Push/Pop");
	println!("Before isEmpty: {}", double_list.is_empty());
	println!("First: {}", double_list.first().unwrap());
	println!("Last: {}", double_list.last().unwrap());
	double_list.clear();
	println!("After isEmpty: {}", double_list.is_empty());

	{
		let mut x:f64 = 0.0f64;
		while x < 10.0f64 {
			double_list.push(x);
			x += 1.0;
		}
	}
	let mut size:usize = double_list.len();
	println!("{}", list_to_string!(double_list));
	{
		let mut _i:usize = 0;
		while _i < size {
			print!(" {}", double_list.pop().unwrap());
			_i += 1;
		}
	}
	println!("");

	println!("Shift/Unshift");
	double_list.clear();
	{
		let mut x:f64 = 0.0f64;
		while x < 10.0f64 {
			double_list.insert(0,x);
			x += 1.0;
		}
	}
	size = double_list.len();
	println!("{}", list_to_string!(double_list));
	{
		let mut _i:usize = 0;
		while _i < size {
			print!(" {}", double_list.remove(0));
			_i += 1;
		}
	}
	println!("");

	println!("Typecast list");
	int32_list = vec![1, 4, 9];
	println!("int32List size: {}", int32_list.len());
	println!("{}", list_to_string!(int32_list));

	println!("bubbaListFunc(5)");
	let mut bubba_list:Vec<isize> = bubba_list_func(5);
	println!("{}", list_to_string!(bubba_list));

	recursive_func(&bubba_list, 0);

	println!("bubbaPassListFunc");
	double_list = CONST_GLOBAL_DOUBLE_LIST.clone();
	println!("{}", bubba_pass_list_func(&double_list));

	println!("bubbaPassListFunc2");
	double_list = CONST_GLOBAL_DOUBLE_LIST.clone();
	bubba_pass_list_func2(&mut double_list);
	size = double_list.len();
	println!("{}", list_to_string!(double_list));

	println!("bubbaPassListFunc3");
	double_list = CONST_GLOBAL_DOUBLE_LIST.clone();
	double_list2 = bubba_pass_list_func3(&double_list);
	size = double_list.len();
	println!("{}", list_to_string!(double_list));
	size = double_list2.len();
	println!("{}", list_to_string!(double_list2));

	println!("bubbaTestMacros");
	let mut macro_list:Vec<f64> = vec![1.0f64, 1.1f64, 2.0f64, 3.0f64];
	bubba_test_macros(&mut macro_list);
	println!("{}", list_to_string!(macro_list));
}

