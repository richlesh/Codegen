#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
mod utils;
use num_enum::IntoPrimitive;
use num_enum::TryFromPrimitive;
use std::sync::atomic::AtomicIsize;

static ClassOneTwo_a_class_member:AtomicIsize = AtomicIsize::new(326);

const AN_INT_CONST:isize = 3;
fn func1_and_func2(an_int:isize, a_bool:bool) -> isize {
	return if a_bool { an_int } else { 0 };
}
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
struct ClassOneTwo {
	a_string_member:String,
	an_int_member:isize,
}
impl ClassOneTwo {
	fn new(x_arg:isize, s_arg:&str) -> ClassOneTwo {
		ClassOneTwo {
			an_int_member: x_arg,
			a_string_member: s_arg.to_string()
		}
	}
	fn get_int(&self) -> isize {
		return self.an_int_member;
	}
	fn get_string(&self) -> String {
		return self.a_string_member.clone();
	}
}
fn main() {
	let mut abc_def:isize = func1_and_func2(326, true);
	println!("{}", abc_def);
	abc_def = func1_and_func2(326, false);
	println!("{}", abc_def);
	abc_def = AN_INT_CONST;
	println!("{}", abc_def);
	let an_object:ClassOneTwo = ClassOneTwo::new(3, "Hello");
	let an_int:isize = an_object.get_int();
	let a_string:String = an_object.get_string();
	let color_red_green_blue:ColorRedGreenBlue = ColorRedGreenBlue::GreenBlue;
	println!("{}", abc_def);
	println!("{}", an_int);
	println!("{}", a_string);
	println!("{}", color_red_green_blue.name());
	println!("{}", <ColorRedGreenBlue as Into<isize>>::into(ColorRedGreenBlue::Blue));
}
