#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
mod utils;

enum_str! {
enum ColorRedGreenBlue {
	RedGreen = 0,
	GreenBlue = 1,
	BlueGreen = 2,
	Red = 10,
	Green = 11,
	Blue = 12,
}
}
enum_str! {
enum DaysOfWeek {
	Monday = 0,
	Tuesday = 1,
	Wednesday = 2,
	Thursday = 3,
	Friday = 4,
	Saturday = 5,
	Sunday = 6,
}
}
fn main() {
	println!("{}", ColorRedGreenBlue::GreenBlue.name());
	println!("{}", ColorRedGreenBlue::GreenBlue as isize);
	println!("{}", ColorRedGreenBlue::Blue.name());
	println!("{}", ColorRedGreenBlue::Blue as isize);
	println!("{}", DaysOfWeek::Tuesday.name());
	println!("{}", DaysOfWeek::Thursday as isize);
}
