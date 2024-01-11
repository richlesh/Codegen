#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
extern crate lazy_static;

lazy_static! {
static ref SC:(isize, f64, &'static str) = (1, 3.1415, "hello");
static ref SD:(isize, f64, &'static str) = (326, 1.618, "goodbye");
}

#[allow(dead_code)]
struct Class1 {
	c:(isize, f64, String),
	d:(isize, f64, String)
}
impl Class1 {
	fn default_build() -> Class1 {
		return Class1 {
			c: (1, 3.1415f64, String::from("hello")),
			d: (326, 1.618f64, String::from("goodbye"))
		};
	}
}
fn main() {
	let _a:Class1 = Class1::default_build();
	let c:(isize, f64, &str) = ((*SC).0,(*SC).1,(*SC).2);
	let d = (326, 1.618, "goodbye");
	let mut a:isize;
	let mut b:f64;
	let mut s:&str;
	(a, b, s) = c;
	println!("{} {} {}", a, b, s);
	(a, b, s) = d;
	println!("{} {} {}", a, b, s);
}
