/******************************************************************************
 * This program demonstrates a significant digits rounding function.
 * 
 * Copyright © 2017 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
mod utils;
use std::f64::consts{E, PI};

fn round_sig_dig(value:f64, sigdigits:isize) -> f64 {
	if value == 0.0f64 {
		return 0.0f64;
	}
	let p:f64 = 10.0f64.powf((sigdigits - (value.abs().log10().floor()) as isize - 1) as f64);
	return value * p.round() / p;
}

fn main() {
// Test with π
	{
		let mut sd:isize = 1;
		while sd <= 16 {
			println!("π to {0} significant digits: {1:.16}", sd, round_sig_dig(PI, sd));
			sd += 1;
		}
	}

// Test with ℯ
	{
		let mut sd:isize = 1;
		while sd <= 16 {
			println!("ℯ to {0} significant digits: {1:.16}", sd, round_sig_dig(E, sd));
			sd += 1;
		}
	}

// Test with 1/π
	{
		let mut sd:isize = 1;
		while sd <= 16 {
			println!("1/π to {0} significant digits: {1:.16e}", sd, round_sig_dig(1.0f64 / PI, sd));
			sd += 1;
		}
	}

// Test with 1e-6/e
	{
		let mut sd:isize = 1;
		while sd <= 16 {
			println!("1e-6/e to {0} significant digits: {1:.16e}", sd, round_sig_dig(1e-6f64 / E, sd));
			sd += 1;
		}
	}
}

