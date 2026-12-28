#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]

fn main() {
	let mut i:isize;
	i = 0;
	while i <= 10 {
		println!("{}", i);
		i += 1;
	}
	{
		let mut j:i64 = 0;
		while j < 10 {
			println!("{}", j);
			j += 2;
		}
	}
	{
		let mut d:f64 = 0.0;
		while d < 10.0 {
			println!("{}", d);
			d += 1.0;
		}
	}
	i = 0;
	while i < 10 {
		if i == 5 {
			break;
		}
		println!("{}", i);
		i += 1;
	}
	{
		let mut j:i64 = 10;
		while j > 0 {
			if i == 5 {
				j -= 1;
				continue;
			}
			println!("{}", j);
			j -= 1;
		}
	}
}
