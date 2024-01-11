#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]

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
}
