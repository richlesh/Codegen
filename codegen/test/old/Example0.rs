/******************************************************************************
 * This program tests basic language features.
 * 
 * Supply a command line argument of "assertion", "invariant", "precondition"
 * or "postcondition" to test assertions with messages.  Use "assert" to test
 * assertion without message.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
mod utils;
use std::env;
use std::error;
use std::process::Command;
use std::sync::Arc;

const global_bool_const_k:bool = true;
const global_byte_const_k:u8 = 0x7F;
const global_char_const_k:char = 'a';
const global_short_const_k:i16 = 32767;
const global_int16_const_k:i16 = 0x7FFF;
const global_int_const_k:isize = 2147483647;
const global_int32_const_k:i32 = 0x7FFFFFFF;
const global_long_const_k:i64 = 9223372036854775807_i64;
const global_int64_const_k:i64 = 0x7FFFFFFF;
const global_double_const_k:f64 = 3.141593f64;
const global_string_const_k:&str = "Hello, World!";
const global_getbyte_t_const_k:u8 = 65;
const global_codepoint_t_const_k:u32 = 65536;

fn bubba_func(a:&str, b:&str, c:f64, d:isize) -> String {
	return String::from(a) + b + &c.to_string() + &d.to_string();
}

fn thrower1() -> Result<(), Arc<dyn error::Error>> {
	return Err(Arc::new(utils::CustomError::NumberFormatError("Test Throw 1".to_string())));
}

fn thrower2() -> Result<(), Arc<dyn error::Error>> {
	return Err(Arc::new(utils::CustomError::RuntimeError("Test Throw 2".to_string())));
}

// One line comment
fn main() {
	let args: Vec<String> = env::args().collect();
	println!("Debug Test");
	utils::debug(global_bool_const_k, String::from("Should see this debug statement."), file!(), line!());
	utils::debug(!global_bool_const_k, String::from("Should not see this debug statement."), file!(), line!());
	utils::debug(true, String::from("Should see this debug statement also."), file!(), line!());
	utils::debug(true, 123.to_string() + &456.to_string() + &768.to_string() + " Concat debug.", file!(), line!());

	println!("UseUnicode Test");
	println!("Unicode");

	println!("Utils Test");
	println!("Utils");

	println!("Language Pragma eq Test");
	const sourceLang:&str = "Source Language: ";
	println!("{}rs", sourceLang);

	println!("Language Pragma Regex Test");
	println!("{}py or rs", sourceLang);

	println!("UseCmdArgs Integer Test");
	println!("UseCmdArgs == 1");

	println!("UseCmdArgs Test");
	println!("Program: {}", utils::program_name().expect("program name should not be empty!"));
	println!("ARGC: {}", (args.len() - 1));

	if args.len() >= 2 {
		println!("Command Arg 1: {}", args[1]);
		assert!(args[1] != "assertion".to_string(), "Assertion bummer");
		assert!(args[1] != "invariant".to_string(), "Invariant bummer");
		assert!(args[1] != "precondition".to_string(), "Precondition bummer");
		assert!(args[1] != "postcondition".to_string(), "Postcondition bummer");
		assert!(args[1] != "assert".to_string(), "args[1] != \"assert\".to_string()");
	}

	if args.len() >= 3 {
		println!("Command Arg 2: {}", args[2]);
	}

	let mut a:String = String::from("C-3PO");
	let mut b:i32 = 32;
	let mut c:f64 = 3.1415f64;
	let mut d:bool = true;
	let mut e:char = 'e';

	println!("{}", global_bool_const_k);
	println!("{}", global_byte_const_k);
	println!("{}", global_char_const_k);
	println!("{}", global_short_const_k);
	println!("{}", global_int16_const_k);
	println!("{}", global_int_const_k);
	println!("{}", global_int32_const_k);
	println!("{}", global_long_const_k);
	println!("{}", global_int64_const_k);
	println!("{}", global_double_const_k);
	println!("{}", global_string_const_k);
	println!("{}", global_getbyte_t_const_k);
	println!("{}", global_codepoint_t_const_k);

	println!("{}", a);
	println!("{}", b);
	println!("{}", c);
	println!("{}", d);
	println!("{}", e);

	a = String::from("Goodbye");
	b = 128;
	c = 1.23f64;
	d = false;
	e = 'f';

	println!("{}", a);
	println!("{}", b);
	println!("{}", c);
	println!("{}", d);
	println!("{}", e);

	print!("Hello, world {}", a);
	print!("{}", '-');
	println!("{}", b);
	b = 326;
	println!("Hello, world {}{}{}", a, '-', b);
	println!("Hello, \u{52}\u{ed}\u{E7}\u{125} \u{263A}😎 \u{1F648}\u{1F649}\u{1F64a}");
	print!("{}{}{}{}", '"', '\t', '\'', '\n');
	print!("'\t\"\t$fred[$x]\t@barney\t$wilma{{$x}}\t%betty\n");

	const four:i32 = 4;
	b = (2 + b.pow(3) * four) as i32;
	println!("{}", b);
	assert!(b == 138583906, "b == 138583906");
	println!("{}", 2_i64.pow(50));
	assert!(2_i64.pow(50) == 1125899906842624_i64, "2_i64.pow(50) == 1125899906842624_i64");
	c = (2.0f64 / 5.0f64).powf(4.0f64);
	println!("{}", (c * 10000.0f64) as isize);
	assert!((c * 10000.0f64) as isize == 256, "(c * 10000.0f64) as isize == 256");
	d = if a == "C-3PO".to_string() { false } else { true };
	assert!(d, "d");
	a = a + " R2-D2 " + &42.to_string();
	println!("{}", a);
	assert!(a == "Goodbye R2-D2 42".to_string(), "a == \"Goodbye R2-D2 42\".to_string()");
	d = if a == "R2-D2".to_string() { true } else { false };
	assert!(!d, "!d");
	d = !d;
	assert!(d, "d");
	println!("b: {} = 0x{}", b, format!("{:x}", b));
	b = !b;
	println!("~b: {} = 0x{}", b, format!("{:x}", b));
	assert!(b == -138583907, "b == -138583907");
	b = !b;
	println!("~~b: {} = 0x{}", b, format!("{:x}", b));
	assert!(b == 138583906, "b == 138583906");
	b = -b;
	c = -c;
	assert!((c * 10000.0f64) as isize == -256, "(c * 10000.0f64) as isize == -256");
	assert!(!(b > 16), "!(b > 16)");
	assert!(b < 16, "b < 16");
	assert!(!(b >= 16), "!(b >= 16)");
	assert!(b <= 16, "b <= 16");
	assert!(!(b == 16), "!(b == 16)");
	assert!(b != 16, "b != 16");
	assert!(!(a > "abc".to_string()), "!(a > \"abc\".to_string())");
	assert!(a < "abc".to_string(), "a < \"abc\".to_string()");
	assert!(!(a >= "abc".to_string()), "!(a >= \"abc\".to_string())");
	assert!(a <= "abc".to_string(), "a <= \"abc\".to_string()");
	assert!(!(a == "abc".to_string()), "!(a == \"abc\".to_string())");
	assert!((a != "abc".to_string()), "(a != \"abc\".to_string())");
	assert!(e < 'g', "e < 'g'");
	assert!('h' > e, "'h' > e");
	assert!(e == 'f', "e == 'f'");

	println!("Test Hex Constants");
	b = 0x12345678;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 305419896, "b == 305419896");
	b = -(0x12345678);
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == -305419896, "b == -305419896");
	b = -0x1234568;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == -19088744, "b == -19088744");
	b = -(-0x1234568);
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 19088744, "b == 19088744");
	b = 0xFFFFFFF;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 268435455, "b == 268435455");
	b = -(0xFFFFFFF);
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == -268435455, "b == -268435455");
	b = -0x80000000;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == -2147483648, "b == -2147483648");
	b = -0x1;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == -1, "b == -1");
	b = -(-0x1);
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 1, "b == 1");

	println!("Test Bit Shift Operators");
	const INITIAL:i32 = 0x12345678;
	b = INITIAL;
	println!("Initial: {} = 0x{}", b, format!("{:x}", b));
	b = b << 4;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 591751040, "b == 591751040");
	b = INITIAL;
	b = b >> 4;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 19088743, "b == 19088743");
	b = INITIAL;
	b = ((b) as u32 >> 4) as i32;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 19088743, "b == 19088743");

	b = -INITIAL;
	println!("Initial: {} = 0x{}", b, format!("{:x}", b));
	b = b << 4;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == -591751040, "b == -591751040");
	b = -INITIAL;
	b = b >> 4;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == -19088744, "b == -19088744");
	b = -INITIAL;
	b = ((b) as u32 >> 4) as i32;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 249346712, "b == 249346712");

	b = 0xA123456;
	println!("Initial: {} = 0x{}", b, format!("{:x}", b));
	b = b << 4;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == -1591524000, "b == -1591524000");
	b = 0xA123456;
	b = b >> 4;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 10560325, "b == 10560325");
	b = 0xA123456;
	b = ((b) as u32 >> 4) as i32;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 10560325, "b == 10560325");

	println!("Test Bit Shift Assignment Operators");
	b = INITIAL;
	println!("Initial: {} = 0x{}", b, format!("{:x}", b));
	b <<= 4;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 0x23456780, "b == 0x23456780");
	b = INITIAL;
	b >>= 4;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 0x1234567, "b == 0x1234567");
	b = INITIAL;
	b = ((b) as u32 >> 4) as i32;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 0x1234567, "b == 0x1234567");

	b = -INITIAL;
	println!("Initial: {} = 0x{}", b, format!("{:x}", b));
	b <<= 4;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == -0x23456780, "b == -0x23456780");
	b = -INITIAL;
	b >>= 4;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == -19088744, "b == -19088744");
	b = -INITIAL;
	b = ((b) as u32 >> 4) as i32;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 0xEDCBA98, "b == 0xEDCBA98");

	println!("Bitwise AND");
	b = INITIAL;
	b = b & -0x5555AAAB;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 35673168, "b == 35673168");
	println!("Bitwise OR");
	b = INITIAL;
	b = b | -0x5555AAAB;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == -0x4541A883, "b == -0x4541A883");
	println!("Bitwise XOR");
	b = INITIAL;
	b = b ^ -0x5555AAAB;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == -0x4761FCD3, "b == -0x4761FCD3");
	b = -1431677611 ^ -0x5555AAAB;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 0, "b == 0");

	println!("Arithmetic and Logic Test");
	b = 16846864;
	println!("b: {}", b);
	println!("c: {}", c);
	println!("d: {}", d);
	d = c > 3.0f64 && b > 16;
	println!("{}", d);
	assert!(!d, "!d");
	d = c > 3.0f64 || b > 16;
	println!("{}", d);
	assert!(d, "d");
	println!("{}", 3.0f64 + ((7.0f64 / 5.0f64) as isize) as f64);
	assert!(3.0f64 + ((7.0f64 / 5.0f64) as isize) as f64 == 4.0f64, "3.0f64 + ((7.0f64 / 5.0f64) as isize) as f64 == 4.0f64");
	println!("{}", 3.0f64 + (b / 5) as f64);
	assert!(3.0f64 + (b / 5) as f64 == 3369375.0f64, "3.0f64 + (b / 5) as f64 == 3369375.0f64");
	println!("{}", f64::from(2) / f64::from(5));
	assert!(f64::from(2) / f64::from(5) == 0.4f64, "f64::from(2) / f64::from(5) == 0.4f64");
	println!("{}", f64::from(b) / f64::from(32));
	assert!(f64::from(b) / f64::from(32) == 526464.5f64, "f64::from(b) / f64::from(32) == 526464.5f64");
	println!("{}", (c / 0.0001f64) as isize);
	assert!((c / 0.0001f64) as isize == -256, "(c / 0.0001f64) as isize == -256");
	println!("{}", (1.0f64 / c * 10000.0f64 - 0.5f64) as isize);
	assert!((1.0f64 / c * 10000.0f64 - 0.5f64) as isize == -390625, "(1.0f64 / c * 10000.0f64 - 0.5f64) as isize == -390625");

	println!("If Statement Test");
	b = 42;
	let mut result:isize;
	if b > 10 {
		result = 1;
	} else if b > 0 {
		result = 2;
	} else if b > -10 {
		result = 3;
	} else {
		result = 4;
	}
	println!("{}", result);
	assert!(result == 1, "result == 1");

	b = 5;
	if b > 10 {
		result = 1;
	} else if b > 0 {
		result = 2;
	} else if b > -10 {
		result = 3;
	} else {
		result = 4;
	}
	println!("{}", result);
	assert!(result == 2, "result == 2");

	b = -5;
	if b > 10 {
		result = 1;
	} else if b > 0 {
		result = 2;
	} else if b > -10 {
		result = 3;
	} else {
		result = 4;
	}
	println!("{}", result);
	assert!(result == 3, "result == 3");

	b = -15;
	if b > 10 {
		result = 1;
	} else if b > 0 {
		result = 2;
	} else if b > -10 {
		result = 3;
	} else {
		result = 4;
	}
	println!("{}", result);
	assert!(result == 4, "result == 4");

	result = 0;
	c = 0.0f64;
	d = false;
	if c >= 0.0f64 {
		result = 1;
		if d {
			result += 1;
		}
	} else {
		result = -1;
	}
	println!("{}", result);
	assert!(result == 1, "result == 1");

	result = 0;
	c = 0.0f64;
	d = true;
	if c >= 0.0f64 {
		result = 1;
		if d {
			result += 1;
		}
	} else {
		result = -1;
	}
	println!("{}", result);
	assert!(result == 2, "result == 2");

	result = 0;
	c = -1.0f64;
	d = false;
	if c >= 0.0f64 {
		result = 1;
		if d {
			result += 1;
		}
	} else {
		result = -1;
	}
	println!("{}", result);
	assert!(result == -1, "result == -1");

	println!("While Statement Test");
	b = 0;
	while b < 10 {
		println!("{}", b);
		if b % 2 == 1 {
			println!("odd");
		}
		b += 1;
	}
	assert!(b == 10, "b == 10");

	loop {
		println!("{}", b);
		b -= 1;
		if !(b > 0) { break; }
	}
	assert!(b == 0, "b == 0");

	println!("For Statement Test");
	let mut last_value:i32 = 0;
	b = 1;
	while b <= 5 {
		println!("{}", b);
		last_value = (b) as i32;
		b += 1;
	}
	assert!(last_value == 5, "last_value == 5");

	last_value = 0;
	b = 1;
	while b < 5 {
		println!("{}", b);
		last_value = (b) as i32;
		b += 1;
	}
	assert!(last_value == 4, "last_value == 4");

	{
		let mut i:i32 = 5;
		while i >= 1 {
			println!("{}", i);
			last_value = i;
			i += -1;
		}
	}
	assert!(last_value == 1, "last_value == 1");

	{
		let mut i:i32 = 5;
		while i > 1 {
			println!("{}", i);
			last_value = i;
			i += -1;
		}
	}
	assert!(last_value == 2, "last_value == 2");

	{
		let mut i:isize = 1;
		while i <= 5 {
			println!("{}", i);
			last_value = (i) as i32;
			i += 2;
		}
	}
	assert!(last_value == 5, "last_value == 5");

	{
		let mut i:isize = 1;
		while i < 9 {
			println!("{}", i);
			last_value = (i) as i32;
			i += 2;
		}
	}
	assert!(last_value == 7, "last_value == 7");

	let mut last_double:f64 = 0.0f64;
	c = 1.0f64;
	while c < 5.0f64 {
		println!("{}", c);
		last_double = c;
		c += 1.0;
	}
	assert!(last_double == 4.0f64, "last_double == 4.0f64");

	c = 1.0f64;
	while c < 7.0f64 {
		println!("{}", c);
		last_double = c;
		c += 2.0f64;
	}
	assert!(last_double == 5.0f64, "last_double == 5.0f64");

	{
		let mut x:f64 = 5.0f64;
		while x > 2.0f64 {
			println!("{}", x);
			last_double = x;
			x += -1.0f64;
		}
	}
	assert!(last_double == 3.0f64, "last_double == 3.0f64");

	{
		let mut x:f64 = 5.0f64;
		while x > 0.0f64 {
			println!("{}", x);
			last_double = x;
			x += -2.0f64;
		}
	}
	assert!(last_double == 1.0f64, "last_double == 1.0f64");

	println!("Old-Style For Statement Test");
	{
		let mut b3:i32 = 0;
		while b3 < 10 {
			if b3 % 2 != 1 {
				println!("{}", b3);
				last_value = b3;
			}
			b3 += 1;
		}
	}
	assert!(last_value == 8, "last_value == 8");

	{
		let mut i:isize = 0;
		while i < 7 {
			if i == 3 {
				break;
			}
			if i == 4 {
				break;
			}
			println!("{}", i);
			last_value = (i) as i32;
			i += 2;
		}
	}
	assert!(last_value == 2, "last_value == 2");

	println!("ForEach Statement Test");
	let mut loop_str:String = String::from("Hello");
	let mut lastChar:char = ' ';
	for ch in loop_str.chars() {
		println!("{}", ch);
		lastChar = ch;
	}
	print!("lastChar: ");
	println!("{}", lastChar);
	assert!(lastChar == 'o', "lastChar == 'o'");

	loop_str = String::from("Hello, wørld! 🥰🇺🇸");
	for ch in loop_str.chars() {
		println!("{}", ch);
	}

	for ch in loop_str.chars() {
		println!("{}", ch);
	}

	println!("Test Result: Hello, \u{52}\u{ed}\u{E7}\u{125}3.141593326");
	a = String::from("Hello, ");
	println!("{}", bubba_func(&a, "\u{52}\u{ed}\u{E7}\u{125}", global_double_const_k, 326));

	println!("Test Result: Same as above but one letter per row.");
	loop_str = bubba_func(&a, "\u{52}\u{ed}\u{E7}\u{125}", global_double_const_k, 326);
	for ch in loop_str.chars() {
		println!("{}", ch);
	}

	println!("Test Result: Alphabet one letter per row.");
	for ch in "abcdefghijklmnopqrstuvwxyz".chars() {
		println!("{}", ch);
	}

	println!("Switch Statement Test");
	let mut f:isize;
	f = 1;
	match f {
		1 => {
			result = 1;
		}
		2|3 => {
			result = 2;
		}
		4|5|6 => {
			result = 4;
		}
		_ => {
			result = 0;
		}
	}
	println!("{}", result);
	assert!(result == 1, "result == 1");

	f = 2;
	match f {
		1 => {
			result = 1;
		}
		2|3 => {
			result = 2;
		}
		4|5|6 => {
			result = 4;
		}
		_ => {
			result = 0;
		}
	}
	println!("{}", result);
	assert!(result == 2, "result == 2");

	f = 3;
	match f {
		1 => {
			result = 1;
		}
		2|3 => {
			result = 2;
		}
		4|5|6 => {
			result = 4;
		}
		_ => {
			result = 0;
		}
	}
	println!("{}", result);
	assert!(result == 2, "result == 2");

	f = 4;
	match f {
		1 => {
			result = 1;
		}
		2|3 => {
			result = 2;
		}
		4|5|6 => {
			result = 4;
		}
		_ => {
			result = 0;
		}
	}
	println!("{}", result);
	assert!(result == 4, "result == 4");

	f = 5;
	match f {
		1 => {
			result = 1;
		}
		2|3 => {
			result = 2;
		}
		4|5|6 => {
			result = 4;
		}
		_ => {
			result = 0;
		}
	}
	println!("{}", result);
	assert!(result == 4, "result == 4");

	f = 6;
	match f {
		1 => {
			result = 1;
		}
		2|3 => {
			result = 2;
		}
		4|5|6 => {
			result = 4;
		}
		_ => {
			result = 0;
		}
	}
	println!("{}", result);
	assert!(result == 4, "result == 4");

	f = 7;
	match f {
		1 => {
			result = 1;
		}
		2|3 => {
			result = 2;
		}
		4|5|6 => {
			result = 4;
		}
		_ => {
			result = 0;
		}
	}
	println!("{}", result);
	assert!(result == 0, "result == 0");

	let mut ch:char = 'b';
	match ch {
		'a' => {
			result = 1;
		}
		'b'|'c' => {
			result = 2;
		}
		'd'|'e'|'f' => {
			result = 4;
		}
		_ => {
			result = 0;
		}
	}
	println!("{}", result);
	assert!(result == 2, "result == 2");

	ch = 'f';
	match ch {
		'a' => {
			result = 1;
		}
		'b'|'c' => {
			result = 2;
		}
		'd'|'e'|'f' => {
			result = 4;
		}
		_ => {
			result = 0;
		}
	}
	println!("{}", result);
	assert!(result == 4, "result == 4");

	const s:&str = "bubba";
	match s {
		"not bubba" => {
			result = 1;
		}
		"mamma"|"daddy" => {
			result = 2;
		}
		"bro"|"sis"|"bubba" => {
			result = 3;
		}
		_ => {
			result = 0;
		}
	}
	println!("{}", result);
	assert!(result == 3, "result == 3");

	println!("Passthrough Statement Test");
	println!("Passthrough code");

	println!("Exec Expression Test");
	let mut exec_value:String = String::from_utf8(Command::new("sh").arg("-c").arg("date").arg("-u").output().expect("failed to execute process").stdout).unwrap();
	println!("Date: {}", exec_value);
	exec_value = String::from_utf8(Command::new("sh").arg("-c").arg("pwd").arg("{1}").output().expect("failed to execute process").stdout).unwrap();
	println!("pwd: {}", exec_value);
	exec_value = String::from_utf8(Command::new("sh").arg("-c").arg("./test.sh").arg("{1}").output().expect("failed to execute process").stdout).unwrap();
	println!("Script: {}", exec_value);

	match (|| -> Result<(), Arc<dyn error::Error>>{
		println!("Try 1");
		thrower1()?;
		return Ok(());
	})() {
		Ok(()) => {},
		Err(ex) => {
			if let Some(ex1) = utils::isCustomErrorType(ex.clone(), utils::CustomError::NumberFormatError("".to_string())){
				println!("Caught {}", format!("{}", ex1));
			} else {
				let ex2 = ex;
				println!("Catch...{}", format!("{}", ex2));
			}
		}
	};
	println!("End Try 1");

	match (|| -> Result<(), Arc<dyn error::Error>>{
		println!("Try 2");
		thrower2()?;
		return Ok(());
	})() {
		Ok(()) => {},
		Err(ex) => {
			if let Some(ex3) = utils::isCustomErrorType(ex.clone(), utils::CustomError::RuntimeError("".to_string())){
				println!("Caught {}", format!("{}", ex3));
			} else {
				let ex4 = ex;
				println!("Catch...{}", format!("{}", ex4));
			}
		}
	};
	println!("End Try 2");

	match (|| -> Result<(), Arc<dyn error::Error>>{
		println!("Try 3");
		thrower2()?;
		return Ok(());
	})() {
		Ok(()) => {},
		Err(ex) => {
			if let Some(ex5) = utils::isCustomErrorType(ex.clone(), utils::CustomError::RuntimeError("".to_string())){
				println!("Caught {}", format!("{}", ex5));
			} else {
				let ex = ex;
				println!("Catch...{}", format!("{}", ex));
			}
		}
	};
	// Rust doesn't support true finally blocks
	{
		println!("This is not universally supported.");
	}
	println!("End Try 3");

}

