/******************************************************************************
 * This program tests tuples.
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
use std::env;

lazy_static! {
	static ref TwoStrings:(String, String) = ("Hello".to_string(), "Goodbye".to_string());
	static ref TwoNumbers:(isize, f64) = (326, 3.14159267f64);
}

fn bubbaTupleFunc(x:isize) -> (isize, isize, isize) {
	let t = (x, x * x, x * x * x);
	return t;
}

fn bubbaPassTupleFunc(t:&(isize, isize, isize)) -> isize {
	return t.0 * t.1 * t.2;
}

fn bubbaPassTupleFunc3(t:&(String, f64)) -> (f64, String) {
	let newT = (t.1, t.0.clone());
	return newT;
}

// This is main

fn main() {
	let args: Vec<String> = env::args().collect();
	let mut Threesome = ("Aloha", true, 123456789_i64);
	let mut Foursome = (3.14f64, "Goodbye", false, 326);

	println!("TwoStrings.first: {}", TwoStrings.0);
	println!("TwoStrings.second: {}", TwoStrings.1);
	println!("TwoNumbers.first: {}", TwoNumbers.0);
	println!("TwoNumbers.second: {}", TwoNumbers.1);
	println!("Threesome.first: {}", Threesome.0);
	println!("Threesome.second: {}", Threesome.1);
	println!("Threesome.third: {}", Threesome.2);
	println!("Foursome.first: {}", Foursome.0);
	println!("Foursome.second: {}", Foursome.1);
	println!("Foursome.third: {}", Foursome.2);
	println!("Foursome.fourth: {}", Foursome.3);
	println!("TwoStrings: {}", tuple_to_string!(TwoStrings));
	println!("TwoNumbers: {}", tuple_to_string!(TwoNumbers));
	println!("Threesome: {}", tuple_to_string!(Threesome));
	println!("Foursome: {}", tuple_to_string!(Foursome));

	let mut bubba1 = bubbaTupleFunc(5);
	println!("bubbaTupleFunc(5): {}", tuple_to_string!(bubba1));
	println!("bubbaPassTupleFunc(): {}", bubbaPassTupleFunc(&bubba1));
	let mut bubba2 = ("PI".to_string(), 3.14159267f64);
	let mut bubba3 = bubbaPassTupleFunc3(&bubba2);
	println!("bubbaPassTupleFunc3(): {}", tuple_to_string!(&bubba2));

	let mut a:isize;
	let mut b:isize;
	let mut c:isize;
	let mut obilisk:(isize, isize, isize);
	obilisk = (1, 4, 9);
	(a, b, c) = obilisk;
	println!("{}", format!("{0}, {1}, {2}", a, b, c));
	let mut d:isize = 1;
	let mut e:isize = 2;
	let mut f:isize = 3;
	(d, e, f) = (3, 4, 5);
	println!("{}", format!("{0}, {1}, {2}", d, e, f));
	let mut g:isize = 1;
	let mut h:isize;
	let mut i:isize = 3;
	(g, h, i) = (6, 7, 8);
	println!("{}", format!("{0}, {1}, {2}", g, h, i));
	let mut j:isize;
	let mut k:isize = 1;
	let mut l:isize;
	(j, k, l) = (9, 10, 11);
	println!("{}", format!("{0}, {1}, {2}", j, k, l));
}

