/******************************************************************************
 * This program demonstrates output formatting using format().
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]

fn main() {
	const first:&str = "First";
	const middle:&str = "Middle";
	const lastname:&str = "Last";
	const left:&str = "Left";
	const center:&str = "Center";
	const right:&str = "Right";
	const favorite:&str = "kerfuffle";
	const i1:i64 = 3261963;
	const i2:i32 = -42;
	const fp1:f64 = 3.1415926f64;
	const fp2:f64 = 2.99792458e9f64;
	const fp3:f64 = -1.234e-4f64;
	let mut x:isize = 500;
	let testArray:Vec<isize> = vec![100, 200, 300];

	let mut s:String = format!("{2}, {0} {1}", first, middle, lastname);
	println!("{}", s);
	s = format!("{0} {1} {2}", left, center, right);
	println!("{}", s);
	println!("Favorite number is {0}", i1);

	{
		let mut i:isize = 0;
		while i <= 1500 {
			if i > 1000 {
				println!("{} Greater than 1000", i);
			} else if i > 100 {
				println!("{} Greater than 100 but less than or equal to 1000", i);
			} else {
				println!("{} Less than or equal to 100", i);
			}
			i += 500;
		}
	}

	println!("Favorite FP is {0}", fp1);

	while x < 505 {
		println!("{}", x);
		x += 1;
	}

	{
		let mut i:isize = 1;
		while i < 5 {
			println!("{}", i);
			i += 1;
		}
	}

	{
		let mut i:isize = 5;
		while i > 1 {
			println!("{}", i);
			i += -1;
		}
	}

	{
		let mut i:isize = 1;
		while i <= 5 {
			println!("{}", i);
			i += 1;
		}
	}

	{
		let mut i:isize = 2;
		while i <= 8 {
			println!("{}", i);
			i += 2;
		}
	}

	x = 10;
	loop {
		println!("{}", x);
		x -= 2;
		if !(x > 0) { break; }
	}

	for i in testArray.iter() {
		println!("{}", i);
	}

	x = 500;
	while x <= 506 {
		match x {
			500|501|502 => {
				println!("500 - 502");
			}
			503 => {
				println!("{}", 503);
			}
			506 => {
				println!("{}", 506);
			}
			_ => {
				println!("Default");
			}
		}
		x += 1;
	}

	println!("Favorite s is {0}", favorite);
	println!("Favorite .2s is {0:.2}", favorite);
	println!("Favorite 11s is     |{0:11}|", favorite);
	println!("Favorite 11.2s is   |{0:11.2}|", favorite);
	println!("Favorite 11.2s is  |{0:<11.2}|", favorite);
	println!("Favorite ^11.2s is  |{0:^11.2}|", favorite);
	println!("Favorite >11.2s is  |{0:>11.2}|", favorite);
	println!("Favorite .11.2s is |{0:.<11.2}|", favorite);
	println!("Favorite *^11.2s is |{0:*^11.2}|", favorite);
	println!("Favorite ->11.2s is |{0:->11.2}|", favorite);

	println!("Favorite d is {0}", i1);
	println!("Another d is {0}", i2);
	println!("Favorite b is {0:b}", i1);
	println!("Another B is {0:b}", i2);
	println!("Favorite o is {0:o}", i1);
	println!("Another o is {0:o}", i2);
	println!("Favorite x is {0:x}", i1);
	println!("Another X is {0:X}", i2);
	println!("Favorite #b is {0:#b}", i1);
	println!("Another #B is {0:#b}", i2);
	println!("Favorite #o is {0:#o}", i1);
	println!("Another #o is {0:#o}", i2);
	println!("Favorite #x is {0:#x}", i1);
	println!("Another #X is {0:#X}", i2);
	println!("Favorite 11d is   |{0:11}|", i1);
	println!("Favorite +11d is  |{0:+11}|", i1);
	println!("Favorite 011d is  |{0:011}|", i1);
	println!("Favorite 011x is  |{0:011x}|", i1);
	println!("Favorite #011x is |{0:#011x}|", i1);

	println!("Favorite f is {0}", fp1);
	println!("Another f is {0}", fp2);
	println!("One more f is {0}", fp3);
	println!("Favorite e is {0:e}", fp1);
	println!("Another e is {0:e}", fp2);
	println!("One more e is {0:e}", fp3);
	println!("Favorite g is {0}", fp1);
	println!("Another g is {0}", fp2);
	println!("One more g is {0}", fp3);
	println!("Favorite .2f is {0:.2}", fp1);
	println!("Another .2f is {0:.2}", fp2);
	println!("One more .2f is {0:.2}", fp3);
	println!("Favorite .2e is {0:.2e}", fp1);
	println!("Another .2e is {0:.2e}", fp2);
	println!("One more .2e is {0:.2e}", fp3);
	println!("Favorite .2g is {0:.2}", fp1);
	println!("Another .2g is {0:.2}", fp2);
	println!("One more .2g is {0:.2}", fp3);
	println!("Favorite 15.2f is |{0:15.2}|", fp1);
	println!("Another 15.2e is  |{0:15.2e}|", fp2);
	println!("One more 15.2g is |{0:15.2}|", fp3);
}

