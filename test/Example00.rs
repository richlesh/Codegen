/******************************************************************************
 * This program tests basic type declarations.
 * 
 * Copyright © 2021 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#![allow(non_snake_case)]
#![allow(unused_assignments)]
mod utils;
use std::env;

static mut globalBool:bool;
static mut globalByte:u8;
static mut globalChar:char;
static mut globalShort:i16;
static mut globalInt16:i16;
static mut globalInt:isize;
static mut globalInt32:i32;
static mut globalLong:i64;
static mut globalInt64:i64;
static mut globalDouble:f64;
static mut globalString:String;
static mut globalGetByte_T:u8;
static mut globalCodePoint_T:i32;
static globalBoolConst:bool = false;
static globalByteConst:u8 = 0x7F;
static globalCharConst:char = 'a';
static globalShortConst:i16 = 32767;
static globalInt16Const:i16 = 0x7FFF;
static globalIntConst:isize = 2147483647;
static globalInt32Const:i32 = 0x7FFFFFFF;
static globalLongConst:i64 = 9223372036854775807_i64;
static globalInt64Const:i64 = 0x7FFFFFFF;
static globalDoubleConst:f64 = 3.141593f64;
static globalStringConst:String = "Hello, World";
static globalGetByte_TConst:u8 = 65;
static globalCodePoint_TConst:i32 = 65;

enum Color {
	red,
	green,
	blue
}
enum Days {
	mon = 1,
	tue = 2,
	wed = 3
}

struct Temperature {
	temperatureInCelsius:f64,
}

fn main() {
	let args: Vec<String> = env::args().collect();
	let mut localBool:bool = true;
	let mut localInt:i32;
	let mut localDouble:f64 = 1.23f64;
	let mut localString:String = "Hello";
	let mut localException:std::error::Error;
	let constInt32:i32 = 326;
	let constInt64:i64 = 3261963_i64;
	let constDouble:f64 = 3.1415926f64;
	let constString:String = "Goodbye";
	let mut boolList:Vec<bool> = Vec::new();
	let mut intList:Vec<isize> = Vec::new();
	let mut codepointList:Vec<i32> = Vec::new();
	let mut exceptionList:Vec<std::error::Error> = Vec::new();
	let mut intMap:HashMap<String, isize> = {};
	let mut exceptionMap:HashMap<String, std::error::Error> = {};
	let mut twoTuple:tuple<isize, String>;
	let mut threeTuple:tuple<String, f64, std::error::Error>;
	let mut reggie:regex = regex(L"^.*x$", ECMAScript | icase);
	let mut c:Color = Color::red;
	let mut t:Temperature = Temperature::new(0.f64);
	let mut int2DList:Vec<Vec<isize>> = Vec::new();
	let mut mapList:Vec<HashMap<String, Color>> = Vec::new();
	let mut tupleList:Vec<tuple<String, isize, f64>> = Vec::new();
	let mut listMap:HashMap<String, Vec<isize>> = {};
	let mut mapMap:HashMap<String, HashMap<String, f64>> = {};
	let mut tupleMap:HashMap<String, tuple<String, isize>> = {};
	let mut fancyTuple:tuple<Vec<isize>, HashMap<String, Temperature>, tuple<String, isize, f64>>;

	localInt = 0x7FFFFFFF;
	println!("localInt: {}", localInt);
	localInt = -0x7FFFFFFF;
	println!("localInt: {}", localInt);
	localInt = -0x80000000;
	println!("localInt: {}", localInt);
	localInt = !(-0x80000000);
	println!("localInt: {}", localInt);
	localInt = -0x1;
	println!("localInt: {}", localInt);
	localInt = -0x1;
	println!("localInt: {}", localInt);

	println!("localBool: {}", localBool);
	println!("localDouble: {}", localDouble);
	println!("localString: {}", localString);
	println!("constInt32: {}", constInt32);
	println!("constInt64: {}", constInt64);
	println!("constDouble: {}", constDouble);
	println!("constString: {}", constString);
	println!("boolList: {}", boolList.len());
	println!("intList: {}", intList.len());
	println!("codepointList: {}", codepointList.len());
	println!("exceptionList: {}", exceptionList.len());
	println!("intMap: {}", intMap.size());
	println!("exceptionMap: {}", exceptionMap.size());
}

