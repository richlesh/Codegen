/******************************************************************************
 * This program tests basic language features.
 * 
 * Supply a command line argument of "assertion", "invariant", "precondition"
 * or "postcondition" to test assertions with messages.  Use "assert" to test
 * assertion without message.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#![allow(non_snake_case)]
#![allow(unused_assignments)]
mod utils;
use std::env;
use std::error;
use std::process::Command;
use std::sync::Arc;

static GLOBAL_BOOL_CONST:bool = true;
static GLOBAL_BYTE_CONST:u8 = 0x7F;
static GLOBAL_CHAR_CONST:char = 'a';
static GLOBAL_SHORT_CONST:i16 = 32767;
static GLOBAL_INT16_CONST:i16 = 0x7FFF;
static GLOBAL_INT_CONST:isize = 2147483647;
static GLOBAL_INT32_CONST:i32 = 0x7FFFFFFF;
static GLOBAL_LONG_CONST:i64 = 9223372036854775807_i64;
static GLOBAL_INT64_CONST:i64 = 0x7FFFFFFF;
static GLOBAL_DOUBLE_CONST:f64 = 3.141593f64;
static GLOBAL_STRING_CONST:&str = "Hello, World!";
static GLOBAL_GETBYTE_T_CONST:u8 = 65;
static GLOBAL_CODEPOINT_T_CONST:i32 = 65536;

fn bubbaFunc(a:&str, b:&str, c:f64, d:isize) -> String {
	return a.to_string() + b + &c.to_string() + &d.to_string();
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
	utils::debug(GLOBAL_BOOL_CONST, "Should see this debug statement.".to_string(), file!(), line!());
	utils::debug(!GLOBAL_BOOL_CONST, "Should not see this debug statement.".to_string(), file!(), line!());
	utils::debug(true, "Should see this debug statement also.".to_string(), file!(), line!());
	utils::debug(true, 123.to_string() + &456.to_string() + &768.to_string() + " Concat debug.", file!(), line!());

	println!("UseUnicode Test");
	println!("Unicode");

	println!("Utils Test");
	println!("Utils");

	println!("Language Pragma eq Test");
	let sourceLang:&str = "Source Language: ";
	println!("{}rs", sourceLang);

	println!("Language Pragma Regex Test");
	println!("{}py or rs", sourceLang);

	println!("UseCmdArgs Integer Test");
	println!("UseCmdArgs == 1");

	println!("UseCmdArgs Test");
	println!("Program: {}", utils::program_name().expect("program name should not be empty!"));
	println!("ARGC: {}", (args.len() - 2));

	if args.len() >= 3 {
		println!("Command Arg 1: {}", args[2]);
		assert!(args[2] != "assertion".to_string(), "Assertion bummer");
		assert!(args[2] != "invariant".to_string(), "Invariant bummer");
		assert!(args[2] != "precondition".to_string(), "Precondition bummer");
		assert!(args[2] != "postcondition".to_string(), "Postcondition bummer");
		assert!(args[2] != "assert".to_string(), "args[2] != \"assert\".to_string()");
	}

	if args.len() >= 4 {
		println!("Command Arg 2: {}", args[3]);
	}

	let mut a:String = "C-3PO".to_string();
	let mut b:i32 = 32;
	let mut c:f64 = 3.1415f64;
	let mut d:bool = true;
	let mut e:char = 'e';

	println!("{}", GLOBAL_BOOL_CONST);
	println!("{}", GLOBAL_BYTE_CONST);
	println!("{}", GLOBAL_CHAR_CONST);
	println!("{}", GLOBAL_SHORT_CONST);
	println!("{}", GLOBAL_INT16_CONST);
	println!("{}", GLOBAL_INT_CONST);
	println!("{}", GLOBAL_INT32_CONST);
	println!("{}", GLOBAL_LONG_CONST);
	println!("{}", GLOBAL_INT64_CONST);
	println!("{}", GLOBAL_DOUBLE_CONST);
	println!("{}", GLOBAL_STRING_CONST);
	println!("{}", GLOBAL_GETBYTE_T_CONST);
	println!("{}", GLOBAL_CODEPOINT_T_CONST);

	println!("{}", a);
	println!("{}", b);
	println!("{}", c);
	println!("{}", d);
	println!("{}", e);

	a = "Goodbye".to_string();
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

	let four:i32 = 4;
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
	let initial:i32 = 0x12345678;
	b = initial;
	println!("Initial: {} = 0x{}", b, format!("{:x}", b));
	b = b << 4;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 591751040, "b == 591751040");
	b = initial;
	b = b >> 4;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 19088743, "b == 19088743");
	b = initial;
	b = ((b) as u32 >> 4) as i32;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 19088743, "b == 19088743");

	b = -initial;
	println!("Initial: {} = 0x{}", b, format!("{:x}", b));
	b = b << 4;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == -591751040, "b == -591751040");
	b = -initial;
	b = b >> 4;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == -19088744, "b == -19088744");
	b = -initial;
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
	b = initial;
	println!("Initial: {} = 0x{}", b, format!("{:x}", b));
	b <<= 4;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 0x23456780, "b == 0x23456780");
	b = initial;
	b >>= 4;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 0x1234567, "b == 0x1234567");
	b = initial;
	b = ((b) as u32 >> 4) as i32;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 0x1234567, "b == 0x1234567");

	b = -initial;
	println!("Initial: {} = 0x{}", b, format!("{:x}", b));
	b <<= 4;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == -0x23456780, "b == -0x23456780");
	b = -initial;
	b >>= 4;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == -19088744, "b == -19088744");
	b = -initial;
	b = ((b) as u32 >> 4) as i32;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 0xEDCBA98, "b == 0xEDCBA98");

	println!("Bitwise AND");
	b = initial;
	b = b & -0x5555AAAB;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == 35673168, "b == 35673168");
	println!("Bitwise OR");
	b = initial;
	b = b | -0x5555AAAB;
	println!("{} = 0x{}", b, format!("{:x}", b));
	assert!(b == -0x4541A883, "b == -0x4541A883");
	println!("Bitwise XOR");
	b = initial;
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
	let mut result:isize = 0;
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
	let mut lastValue:i32 = 0;
	b = 1;
	while b <= 5 {
		println!("{}", b);
		lastValue = (b) as i32;
		b += 1;
	}
	assert!(lastValue == 5, "lastValue == 5");

	lastValue = 0;
	b = 1;
	while b < 5 {
		println!("{}", b);
		lastValue = (b) as i32;
		b += 1;
	}
	assert!(lastValue == 4, "lastValue == 4");

	{
		let mut i:i32 = 5;
		while i >= 1 {
			println!("{}", i);
			lastValue = i;
			i += -1;
		}
	}
	assert!(lastValue == 1, "lastValue == 1");

	{
		let mut i:i32 = 5;
		while i > 1 {
			println!("{}", i);
			lastValue = i;
			i += -1;
		}
	}
	assert!(lastValue == 2, "lastValue == 2");

	{
		let mut i:isize = 1;
		while i <= 5 {
			println!("{}", i);
			lastValue = (i) as i32;
			i += 2;
		}
	}
	assert!(lastValue == 5, "lastValue == 5");

	{
		let mut i:isize = 1;
		while i < 9 {
			println!("{}", i);
			lastValue = (i) as i32;
			i += 2;
		}
	}
	assert!(lastValue == 7, "lastValue == 7");

	let mut lastDouble:f64 = 0.0f64;
	c = 1.0f64;
	while c < 5.0f64 {
		println!("{}", c);
		lastDouble = c;
		c += 1.0;
	}
	assert!(lastDouble == 4.0f64, "lastDouble == 4.0f64");

	c = 1.0f64;
	while c < 7.0f64 {
		println!("{}", c);
		lastDouble = c;
		c += 2.0f64;
	}
	assert!(lastDouble == 5.0f64, "lastDouble == 5.0f64");

	{
		let mut x:f64 = 5.0f64;
		while x > 2.0f64 {
			println!("{}", x);
			lastDouble = x;
			x += -1.0f64;
		}
	}
	assert!(lastDouble == 3.0f64, "lastDouble == 3.0f64");

	{
		let mut x:f64 = 5.0f64;
		while x > 0.0f64 {
			println!("{}", x);
			lastDouble = x;
			x += -2.0f64;
		}
	}
	assert!(lastDouble == 1.0f64, "lastDouble == 1.0f64");

	println!("Old-Style For Statement Test");
	{
		let mut b3:i32 = 0;
		while b3 < 10 {
			if b3 % 2 != 1 {
				println!("{}", b3);
				lastValue = b3;
			}
			b3 += 1;
		}
	}
	assert!(lastValue == 8, "lastValue == 8");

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
			lastValue = (i) as i32;
			i += 2;
		}
	}
	assert!(lastValue == 2, "lastValue == 2");

	println!("ForEach Statement Test");
	let mut loopStr:String = "Hello".to_string();
	let mut lastChar:char = ' ';
	for ch in loopStr.chars() {
		println!("{}", ch);
		lastChar = ch;
	}
	println!("lastChar: {}", lastChar);
	assert!(lastChar == 'o', "lastChar == 'o'");

	loopStr = "Hello, world! 🥰🇺🇸".to_string();
	for ch in loopStr.chars() {
		println!("{}", ch);
	}

	for ch in loopStr.chars() {
		println!("{}", ch);
	}

	println!("Test Result: Hello, \u{52}\u{ed}\u{E7}\u{125}3.141593326");
	a = "Hello, ".to_string();
	println!("{}", bubbaFunc(&a, "\u{52}\u{ed}\u{E7}\u{125}", GLOBAL_DOUBLE_CONST, 326));

	println!("Test Result: Same as above but one letter per row.");
	loopStr = bubbaFunc(&a, "\u{52}\u{ed}\u{E7}\u{125}", GLOBAL_DOUBLE_CONST, 326);
	for ch in loopStr.chars() {
		println!("{}", ch);
	}

	println!("Test Result: Alphabet one letter per row.");
	for ch in "abcdefghijklmnopqrstuvwxyz".chars() {
		println!("{}", ch);
	}

	println!("Switch Statement Test");
	let mut f:isize = 0;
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

	let s:String = "bubba".to_string();
	match s.as_str() {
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
	let mut execValue:String = String::from_utf8(Command::new("sh").arg("-c").arg("date").arg("-u").output().expect("failed to execute process").stdout).unwrap();
	println!("Date: {}", execValue);
	execValue = String::from_utf8(Command::new("sh").arg("-c").arg("ls").arg("*.*").output().expect("failed to execute process").stdout).unwrap();
	println!("Source Files: {}", execValue);

	match (|| -> Result<(), Arc<dyn error::Error>>{
		println!("Try 1");
		thrower1()?;
		return Ok(());
	})() {
		Ok(()) => {},
		Err(ex) => {
			if let Some(ex) = utils::isCustomErrorType(ex.clone(), utils::CustomError::NumberFormatError("".to_string())){
				println!("Caught {}", format!("{}", ex));
			} else {
				println!("CatchAll{}", format!("{}", ex));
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
			if let Some(ex) = utils::isCustomErrorType(ex.clone(), utils::CustomError::NumberFormatError("".to_string())){
				println!("Caught {}", format!("{}", ex));
			} else {
				println!("CatchAll {}", format!("{}", ex));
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
			if let Some(ex) = utils::isCustomErrorType(ex.clone(), utils::CustomError::NumberFormatError("".to_string())){
				println!("Caught {}", format!("{}", ex));
			} else {
				println!("Catch...");
			}
		}
	};
	// Rust doesn't support true finally blocks
	{
		println!("This is not universally supported.");
	}
	println!("End Try 3");

}

