#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]

const i:isize = 32;
const j:isize = -64;
fn main() {
	let b:bool = true;
	let B:bool = false;
	let f:f64 = 32.0;
	let h:f64 = -128.0;
	let s:&str = "Hello";
	println!("{} {}", if b {"TRUE"} else {"FALSE"}, if B {"TRUE"} else {"FALSE"});
	print!("{} {}", i, j);
	println!("{} {}", f, h);
	println!("{}", s);
	print!("{} {} {}", i, s, f);
	println!("");
	print!("{} {} {}", s, h, j);
	println!("");
	println!("{} {} Goodbye", i, j);
	println!("Goodbye {} {}", h, f);
}
