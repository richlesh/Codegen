#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
extern crate lazy_static;

lazy_static! {
	static ref Class1_pi:f64 = 3.1415926;
	static ref Class1_s:String = String::from("");
	static ref Class1_t:String = String::from("hello");
	static ref Class1_u:String = String::from("bye");
}

const i:isize = 32;
const j:isize = -64;
const k:isize = 60 * 60 * 24;
const m:isize = 326 / 2;
struct Class1 {
}
impl Class1 {
}
fn main() {
	let f:f64 = 32.0;
	let g:f64 = 0.0;
	let h:f64 = -128.0;
	println!("{} {} {}", *Class1_s, *Class1_t, *Class1_u);
	println!("{} {} {} {}", i, j, k, m);
	println!("{} {} {} {}", f, g, h, *Class1_pi);
}
