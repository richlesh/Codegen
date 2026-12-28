#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
extern crate lazy_static;
#[macro_use]
mod utils;

lazy_static! {
	static ref SC:(isize, f64, String) = (1, 3.1415, "hello".to_string());
	static ref SD:(isize, f64, String) = (326, 1.618, "goodbye".to_string());
}

struct Class1 {
	c:(isize, f64, String),
	d:(isize, f64, String),
}
impl Class1 {
	fn new() -> Class1 {
		Class1 {
			c: (1, 3.1415, "hello".to_string()),
			d: (326, 1.618, "goodbye".to_string())
		}
	}
}
fn main() {
	let c = SC.clone();
	let d = (326, 1.618, "goodbye".to_string());
	let mut a:isize;
	let mut b:f64;
	let mut s:String;
	println!("{}", tuple_to_string!(c));
	(a, b, s) = c;
	println!("{} {} {}", a, b, s);
	println!("{}", tuple_to_string!(d));
	(a, b, s) = d;
	println!("{} {} {}", a, b, s);
}
