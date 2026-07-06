#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]

fn main() {
	let v:Vec<isize> = vec![1, 2, 3, 4];
	let s:&str = "Hello";
	for i in &v {
		println!("{}", i);
	}
	for i in &v {
		println!("{}", i);
	}
	for c in s.chars() {
		println!("{}", c);
	}
}
