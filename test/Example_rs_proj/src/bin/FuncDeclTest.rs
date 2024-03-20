#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]

fn Func1(a:isize, b:bool) -> isize {
	return if b { a } else { 0 };
}
fn Func2(s:&str) -> String {
	return String::from(s) + "!";
}
fn main() {
	let mut a:isize = Func1(326, true);
	println!("{}", a);
	a = Func1(326, false);
	println!("{}", a);
	let s:String = "Hello".to_string();
	let s2:String = Func2(&s);
	let s3:String = Func2("Goodbye");
	println!("{}", s2);
	println!("{}", s3);
}
