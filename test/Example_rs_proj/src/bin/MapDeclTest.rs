#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
extern crate lazy_static;
#[macro_use]
mod utils;
use std::collections::HashMap;

lazy_static! {
	static ref sa:HashMap<String, isize> = HashMap::new();
	static ref sb:HashMap<String, isize> = HashMap::new();
	static ref sc:HashMap<String, isize> = HashMap::new();
	static ref sd:HashMap<String, isize> = HashMap::new();
	static ref se:HashMap<String, isize> = HashMap::new();
}

struct Class1 {
	a:HashMap<String, isize>,
	b:HashMap<String, isize>,
	c:HashMap<String, isize>,
	d:HashMap<String, isize>,
	e:HashMap<String, isize>,
}
impl Class1 {
	fn new() -> Class1 {
		Class1 {
			a: [
			("a".to_string(), 1),
			("b".to_string(), 2),
			("c".to_string(), 3)].into(),
			b: [
			("d".to_string(), 1),
			("e".to_string(), 2),
			("f".to_string(), 3)].into(),
			c: [
			("g".to_string(), 1),
			("h".to_string(), 5),
			("i".to_string(), 9)].into(),
			d: HashMap::new(),
			e: HashMap::new()
		}
	}
}
fn main() {
	let mut ma:HashMap<String, isize> = HashMap::new();
	ma.insert("red".to_string(), 1);
	ma.insert("blue".to_string(), 2);
	let mut mb:HashMap<String, isize> = ma.clone();
	mb.insert("yellow".to_string(), 3);
	let mc:HashMap<String, isize> = [
		("g".to_string(), 1),
		("h".to_string(), 2),
		("i".to_string(), 3)
	].into();
	let md:HashMap<String, isize> = [
		("j".to_string(), 1),
		("k".to_string(), 5),
		("l".to_string(), 9)
	].into();
	println!("{}", map_to_string!(ma));
	println!("{}", map_to_string!(mb));
	println!("{}", map_to_string!(mc));
	println!("{}", map_to_string!(md));
	println!("{}", mb.get("blue").unwrap());
	println!("{}", if mb.contains_key("green") {"TRUE"} else {"FALSE"});
}
