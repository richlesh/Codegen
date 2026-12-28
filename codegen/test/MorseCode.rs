/******************************************************************************
 * This program converts text to Morse code.
 * 
 * Copyright © 2021 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
extern crate lazy_static;
use std::env;
use std::process;

lazy_static! {
	static ref mut MORSE_CODE:Vec<String> = vec![
	"   ",									// 
	"−·−·−−",								// !
	"·−··−·",								// "
	"",										// #
	"···−··−",								// $
	"",										// %
	"·−···",								// &
	"·−−−−·",								// '
	"−·−−·",								// (
	"−·−−·−",								// )
	"",										// *
	"·−·−·",								// +
	"−−··−−",								// ,
	"−····−",								// -
	"·−·−·−",								// .
	"−··−·",								// /
	"−−−−−",								// 0
	"·−−−−",								// 1
	"··−−−",								// 2
	"···−−",								// 3
	"····−",								// 4
	"·····",								// 5
	"−····",								// 6
	"−−···",								// 7
	"−−−··",								// 8
	"−−−−·",								// 9
	"−−−···",								// :
	"−·−·−·",								// ;
	"",										// <
	"−···−",								// =
	"",										// >
	"··−−··",								// ?
	"·−−·−·",								// @
	"· −",									// A
	"−···",									// B
	"−·−·",									// C
	"−··",									// D
	"·",									// E
	"··−·",									// F
	"−−·",									// G
	"····",									// H
	"··",									// I
	"·−−−",									// J
	"−·−",									// K
	"·−··",									// L
	"−−",									// M
	"−·",									// N
	"−−−",									// O
	"·−−·",									// P
	"−−·−",									// Q
	"·−·",									// R
	"···",									// S
	"−",									// T
	"··−",									// U
	"···−",									// V
	"·−−",									// W
	"−··−",									// X
	"−·−−",									// Y
	"−−··",									// Z
	"",										// [
	"",										// \
	"",										// ]
	"",										// ^
	"··−−·−"								// _
];
}

fn main() {
	let args: Vec<String> = env::args().collect();
	if args.len() == 1 {
		println!("Syntax: MorseCode {{message}}");
		process::exit(1);
	}

	{
		let mut m:isize = 1;
		while m <= (args.len() - 1) {
			if m != 1 {
				print!("   ");
			}
			let mut first:bool = true;
			for c in args[m].chars() {
				let mut cp:u32 = c as u32;
				if cp < 32 || cp >= 128 {
					continue;
				}
				if cp >= 96 {
					cp -= 32;
				}
				if !first {
					print!(" ");
				}
				print!("{}", MORSE_CODE[cp - 32]);
				first = false;
			}
			m += 1;
		}
	}
	println!("");
}

