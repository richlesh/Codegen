#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
extern crate lazy_static;
#[macro_use]
mod utils;

lazy_static! {
	static ref SA:Vec<isize> = vec![1, 2, 3];
	static ref SB:Vec<isize> = SA[..].to_vec();
	static ref SC:Vec<isize> = vec![1, 4, 9];
	static ref SD:Vec<isize> = vec![0; 10];
	static ref SE:Vec<isize> = Vec::new();
}

struct Class1 {
	ma:Vec<isize>,
	mb:Vec<isize>,
	mc:Vec<isize>,
}
impl Class1 {
	fn new() -> Class1 {
		Class1 {
			ma: vec![],
			mb: vec![1, 2, 3, 4],
			mc: vec![1, 5, 9]
		}
	}
}
fn main() {
	let mut a:Vec<isize> = vec![0; 16];
	a.push(10);
	a.push(20);
	a.push(30);
	a.pop().unwrap();
	let mut b:Vec<isize> = a.clone();
	let c:Vec<isize> = vec![1, 2, 3, 4];
	let d:Vec<isize> = vec![1, 4, 9, 16];
	let e:Vec<isize> = Vec::new();
	let mut f:Vec<isize> = a[..].to_vec();

	b[0] = 1;
	b[1] = 2;
	f[0] = 3;
	println!("{}", list_to_string!(SA));
	println!("{}", list_to_string!(SB));
	println!("{}", list_to_string!(SC));
	println!("{}", list_to_string!(SD));
	println!("{}", list_to_string!(SE));

	println!("{}", list_to_string!(a));
	println!("{}", list_to_string!(b));
	println!("{}", list_to_string!(c));
	println!("{}", list_to_string!(d));
	println!("{}", list_to_string!(e));
	println!("{}", list_to_string!(f));
}
