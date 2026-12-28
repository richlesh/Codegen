#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]

fn Func1(f:f64) -> () {
	if f < 64.0 {
		println!("Less");
	}
	if f < 64.0 {
		println!("Less");
	} else {
		println!("Equal or More");
	}
	if f < 64.0 {
		println!("Less");
	} else if f > 64.0 {
		println!("More");
	} else {
		println!("Equal");
	}
}
fn main() {
	let mut f:f64 = 32.0;
	Func1(f);
	f = 64.0;
	Func1(f);
	f = 65.0;
	Func1(f);
}
