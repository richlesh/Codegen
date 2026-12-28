#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
mod utils;
use num_enum::IntoPrimitive;
use num_enum::TryFromPrimitive;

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
	let mut value:isize = ColorRedGreenBlue::GreenBlue.into();
	println!("{}", value);
	println!("{}", ColorRedGreenBlue::Blue.name());
	value = ColorRedGreenBlue::Blue.into();
	println!("{}", value);
	println!("{}", DaysOfWeek::Tuesday.name());
	value = DaysOfWeek::Thursday.into();
	println!("{}", value);
	let dow:DaysOfWeek = DaysOfWeek::Wednesday;
	println!("{}", dow.name());
	value = dow.into();
	println!("{}", value);
	let color:ColorRedGreenBlue = ColorRedGreenBlue::try_from(12).unwrap();
	println!("{}", color.name());
	value = color.into();
	println!("{}", value);
	let dow2:DaysOfWeek = DaysOfWeek::try_from(3).unwrap();
	println!("{}", dow2.name());
	value = dow2.into();
	println!("{}", value);
	let mut b:bool = dow == dow2;
	println!("{}", if b {"TRUE"} else {"FALSE"});
	b = dow == DaysOfWeek::Wednesday;
	println!("{}", if b {"TRUE"} else {"FALSE"});
}
