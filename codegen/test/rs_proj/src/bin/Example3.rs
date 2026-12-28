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
	static ref TWO_STRINGS:(String, String) = (String::from("Hello"), String::from("Goodbye"));
	static ref TWO_NUMBERS:(isize, f64) = (326, 3.14159267f64);
}

fn bubba_tuple_func(x:isize) -> (isize, isize, isize) {
	let t = (x, x * x, x * x * x);
	return t;
}

fn bubba_pass_tuple_func(t:&(isize, isize, isize)) -> isize {
	return t.0 * t.1 * t.2;
}

fn bubba_pass_tuple_func3(t:&(String, f64)) -> (f64, String) {
	let new_t = (t.1, t.0.clone());
	return new_t;
}

// This is main

fn main() {
	let args: Vec<String> = env::args().collect();
	let mut threesome = ("Aloha", true, 123456789_i64);
	let mut foursome = (3.14f64, "Goodbye", false, 326);

	println!("TwoStrings.first: {}", TWO_STRINGS.0);
	println!("TwoStrings.second: {}", TWO_STRINGS.1);
	println!("TwoNumbers.first: {}", TWO_NUMBERS.0);
	println!("TwoNumbers.second: {}", TWO_NUMBERS.1);
	println!("Threesome.first: {}", threesome.0);
	println!("Threesome.second: {}", threesome.1);
	println!("Threesome.third: {}", threesome.2);
	println!("Foursome.first: {}", foursome.0);
	println!("Foursome.second: {}", foursome.1);
	println!("Foursome.third: {}", foursome.2);
	println!("Foursome.fourth: {}", foursome.3);
	println!("TwoStrings: {}", tuple_to_string!(TWO_STRINGS));
	println!("TwoNumbers: {}", tuple_to_string!(TWO_NUMBERS));
	println!("Threesome: {}", tuple_to_string!(threesome));
	println!("Foursome: {}", tuple_to_string!(foursome));

	let mut bubba1 = bubba_tuple_func(5);
	println!("bubbaTupleFunc(5): {}", tuple_to_string!(bubba1));
	println!("bubbaPassTupleFunc(): {}", bubba_pass_tuple_func(&bubba1));
	let mut bubba2 = (String::from("PI"), 3.14159267f64);
	let mut bubba3 = bubba_pass_tuple_func3(&bubba2);
	println!("bubbaPassTupleFunc3(): {}", tuple_to_string!(&bubba2));

	let mut a:isize;
	let mut b:isize;
	let mut c:isize;
	let mut obilisk:(isize, isize, isize);
	obilisk = (1, 4, 9);
	(a, b, c) = obilisk;
	println!("{0}, {1}, {2}", a, b, c);
	let mut d:isize = 1;
	let mut e:isize = 2;
	let mut f:isize = 3;
	(d, e, f) = (3, 4, 5);
	println!("{0}, {1}, {2}", d, e, f);
	let mut g:isize = 1;
	let mut h:isize;
	let mut i:isize = 3;
	(g, h, i) = (6, 7, 8);
	println!("{0}, {1}, {2}", g, h, i);
	let mut j:isize;
	let mut k:isize = 1;
	let mut l:isize;
	(j, k, l) = (9, 10, 11);
	println!("{0}, {1}, {2}", j, k, l);
}

