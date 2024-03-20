#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
mod utils;

fn testfunc(i:f64) -> f64 {
	assert!(i >= 0.0, "Sqrt arg must be non-negative!");
	let j:f64 = i.sqrt();
	assert!(j >= 0.0, "Sqrt result must be non-negative!");
	return j;
}
fn main() {
	let mut i:f64 = 3.0;
	assert!(i == 3.0, "i == 3.0");
	i = testfunc(i);
	assert!(i <= 3.0, "i <= 3.0");
	println!("{}", i);
	utils::debug(i < 0.0, String::from("i is negative: ") + &i.to_string(), file!(), line!());
	assert!(i > 0.0, "i > 0.0");
	assert!(i > 0.0, "i > 0.0");
	assert!(i > 0.0, "i > 0.0");
	assert!(i > 0.0, "i > 0.0");
	assert!(i < 0.0, "i must be negative!");
}
