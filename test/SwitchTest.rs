#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]

fn Func1(i:isize) -> () {
	match i {
		1 => {
			println!("{}", 1);
		}
		2 => {
			println!("{}", 2);
		}
		_ => todo!()
	}
}
fn Func2(c:char) -> () {
	match c {
		'A'|'B'|'C' => {
			println!("ABC");
		}
		'D'|'E'|'F' => {
			println!("DEF");
		}
		_ => {
			println!("Default");
		}
	}
}
fn Func3(s:&str) -> () {
	match s {
		"Hello" => {
			println!("Hello");
		}
		"Goodbye"|"Adios" => {
			println!("Chao");
		}
		_ => {
			println!("Default");
		}
	}
}
fn main() {
	let mut i:isize = 1;
	Func1(i);
	i = 2;
	Func1(i);
	let mut c:char = 'A';
	Func2(c);
	c = 'B';
	Func2(c);
	c = 'C';
	Func2(c);
	Func2('D');
	Func2('E');
	Func2('F');
	Func2('G');
	let mut s:&str = "Hello";
	Func3(s);
	s = "Adios";
	Func3(s);
	Func3("Nothing");
}
