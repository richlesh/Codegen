#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]

fn Func1(a:isize, b:bool) -> isize {
	return if b { a } else { 0 };
}
fn main() {
	let mut a:isize = Func1(326, true);
	println!("{}", a);
	a = Func1(326, false);
	println!("{}", a);
}
