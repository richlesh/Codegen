#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]

fn main() {
	let mut i:isize = 10;
	while i > 0 {
		println!("{}", i);
		i -= 1;
	}
	loop {
		println!("{}", i);
		i += 1;
		if !(i < 10) { break; }
	}
}
