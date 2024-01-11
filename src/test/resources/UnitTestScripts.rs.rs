<<<<<<<<<<<<<<<<<<<< AssertionsTest
#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]

fn testfunc(i:f64) -> f64 {
	assert!(i >= 0.0, "Sqrt arg must be non-negative!");
	let j:f64 = i.sqrt();
	assert!(j >= 0.0, "Sqrt result must be non-negative!");
	return j;
}
fn main() {
	let mut i:f64 = 3.0;
	assert!(i == 3.0, "i == 3.0");
	i = testfunc(i);
	assert!(i <= 3.0, "i <= 3.0");
	println!("{}", i);
}
<<<<<<<<<<<<<<<<<<<< ClassDeclTest
#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
extern crate lazy_static;
#[macro_use]
mod utils;

lazy_static! {
	static ref ClassOneTwo_a_class_member:isize = 326;
}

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
	abc_def = *AN_INT_CONST;
	println!("{}", abc_def);
	let an_object:ClassOneTwo = ClassOneTwo::new(3, "Hello");
	let an_int:isize = an_object.get_int();
	let a_string:String = an_object.get_string();
	let color_red_green_blue:ColorRedGreenBlue = ColorRedGreenBlue::GreenBlue;
	println!("{}", abc_def);
	println!("{}", an_int);
	println!("{}", a_string);
	println!("{}", color_red_green_blue.name());
	println!("{}", ColorRedGreenBlue::Blue as isize);
}
<<<<<<<<<<<<<<<<<<<< CommentsTest
#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]

// This is a comment
/******************************************************************************
 * This is a
 * multi-line
 * comment
 *****************************************************************************/
fn main() {
	println!("Hello");
}
<<<<<<<<<<<<<<<<<<<< EnumDeclTest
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
<<<<<<<<<<<<<<<<<<<< EvalTest
#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]

fn main() {
	println!("True");
	println!("2");
	println!("2");
	println!("!2");
	println!("3");
}
<<<<<<<<<<<<<<<<<<<< FileTest
#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]

fn main() {
	println!("Hello");
}
<<<<<<<<<<<<<<<<<<<< ForEachTest
#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]

fn main() {
	let v:Vec<isize> = vec![1, 2, 3, 4];
	let s:&str = "Hello";
	for i in &v {
		println!("{}", i);
	}
	for i in &v {
		println!("{}", i);
	}
	for c in s.chars() {
		println!("{}", c);
	}
}
<<<<<<<<<<<<<<<<<<<< ForTest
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
<<<<<<<<<<<<<<<<<<<< FuncDeclTest
#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]

fn Func1(a:isize, b:bool) -> isize {
	return if b { a } else { 0 };
}
fn main() {
	let mut a:isize = Func1(326, true);
	println!("{}", a);
	a = Func1(326, false);
	println!("{}", a);
}
<<<<<<<<<<<<<<<<<<<< IfTest
#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]

fn Func1(f:f64) -> () {
	if f < 64.0 {
		println!("Less");
	}
	if f < 64.0 {
		println!("Less");
	} else {
		println!("Equal or More");
	}
	if f < 64.0 {
		println!("Less");
	} else if f > 64.0 {
		println!("More");
	} else {
		println!("Equal");
	}
}
fn main() {
	let mut f:f64 = 32.0;
	Func1(f);
	f = 64.0;
	Func1(f);
	f = 65.0;
	Func1(f);
}
<<<<<<<<<<<<<<<<<<<< ListDeclTest
#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
extern crate lazy_static;
#[macro_use]
mod utils;

lazy_static! {
	static ref mut a:Vec<isize> = vec![1, 2, 3];
	static ref mut b:Vec<isize> = a;
	static ref mut c:Vec<isize> = Vec::new();
	static ref mut d:Vec<isize> = Vec::new();
	static ref mut e:Vec<isize> = Vec::new();
}

struct Class1 {
	a:Vec<isize>,
	b:Vec<isize>,
	c:Vec<isize>,
	d:Vec<isize>,
	e:Vec<isize>
}
impl Class1 {
	fn new() -> Class1 {
		let mut self0:Class1;
		self0.a = Vec::new();
		self0.b = self0.a;
		self0.c = vec![1, 2, 3, 4];
		self0.d = vec![1, 5, 9];
		self0.e = Vec::new();
		return self0;
	}
}
fn main() {
	let mut ma:Vec<isize> = Vec::with_capacity(32);
	let mut mb:Vec<isize> = ma;
	let mut mc:Vec<isize> = vec![1, 2, 3, 4];
	let mut md:Vec<isize> = vec![1, 5, 9];
	let mut me:Vec<isize> = Vec::new();
}
<<<<<<<<<<<<<<<<<<<< MapDeclTest
use std::collections::HashMap;
use std::sync::Arc;

lazy_static! {
	static ref mut a:HashMap<String, isize> = HashMap::new();
	static ref mut b:HashMap<String, isize> = HashMap::new();
	static ref mut c:HashMap<String, isize> = HashMap::new();
	static ref mut d:HashMap<String, isize> = HashMap::new();
	static ref mut e:HashMap<String, isize> = HashMap::new();
}

struct Class1 {
	a:HashMap<Arc<String>, isize>,
	b:HashMap<Arc<String>, isize>,
	c:HashMap<Arc<String>, isize>,
	d:HashMap<Arc<String>, isize>,
	e:HashMap<Arc<String>, isize>
}
impl Class1 {
	fn new(&self) -> Class1 {
		self.a = [
			("a", 1),
			("b", 2),
			("c", 3)];
		self.b = self.a;
		self.c = [
			("d", 1),
			("e", 5),
			("f", 9)];
		self.d = HashMap::new();
		self.e = HashMap::new();
	}
}
fn main() {
	let mut ma:HashMap<String, isize> = HashMap::new();
	let mut mb:HashMap<String, isize> = ma;
	let mut mc:HashMap<String, isize> = [
		["g", 1],
		["h", 2],
		["i", 3]
	];
	let mut md:HashMap<String, isize> = [
		["j", 1],
		["k", 5],
		["l", 9]
	];
}
<<<<<<<<<<<<<<<<<<<< PrintTest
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
	println!("{} {}", b, B);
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
<<<<<<<<<<<<<<<<<<<< ScalarDeclTest
#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
extern crate lazy_static;

lazy_static! {
	static ref Class1_pi:f64 = 3.1415926;
	static ref Class1_s:String = String::from("");
	static ref Class1_t:String = String::from("hello");
	static ref Class1_u:String = String::from("bye");
}

const i:isize = 32;
const j:isize = -64;
const k:isize = 60 * 60 * 24;
const m:isize = 326 / 2;
struct Class1 {
}
impl Class1 {
}
fn main() {
	let f:f64 = 32.0;
	let g:f64 = 0.0;
	let h:f64 = -128.0;
	println!("{} {} {}", *Class1_s, *Class1_t, *Class1_u);
	println!("{} {} {} {}", i, j, k, m);
	println!("{} {} {} {}", f, g, h, *Class1_pi);
}
<<<<<<<<<<<<<<<<<<<< SwitchTest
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
<<<<<<<<<<<<<<<<<<<< TryCatchTest
#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
mod utils;
use std::error;
use std::sync::Arc;

fn testfunc(i:f64) -> Result<f64, Arc<dyn error::Error>> {
	if i < 0.0 {
		return Err(Arc::new(utils::CustomError::InvalidArgumentError("message".to_string())));
	}
	return Ok(i.sqrt());
}
fn main() {
	let mut i:f64 = 3.0;
	match (|| -> Result<(), Arc<dyn error::Error>>{
		i = testfunc(i)?;
		println!("{}", i);
		return Ok(());
	})() {
		Ok(()) => {},
		Err(ex) => {
			if let Some(ex_) = utils::isCustomErrorType(ex.clone(), utils::CustomError::InvalidArgumentError("".to_string())){
				println!("Runtime Exception");
			} else if let Some(ex_) = utils::isCustomErrorType(ex.clone(), utils::CustomError::RuntimeError("".to_string())){
				println!("Runtime Exception");
			} else if let Some(ex_) = utils::isCustomErrorType(ex.clone(), utils::CustomError::GenericError("".to_string())){
				println!("Basic Exception");
			} else {
				println!("... Exception");
			}
		}
	};
}
<<<<<<<<<<<<<<<<<<<< TupleDeclTest
#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
extern crate lazy_static;
//use std::sync::Arc;

lazy_static! {
static ref SC:(isize, f64, &'static str) = (1, 3.1415, "hello");
static ref SD:(isize, f64, &'static str) = (326, 1.618, "goodbye");
}

#[allow(dead_code)]
struct Class1 {
	c:(isize, f64, String),
	d:(isize, f64, String)
}
impl Class1 {
	fn default_build() -> Class1 {
		return Class1 {
			c: (1, 3.1415f64, String::from("hello")),
			d: (326, 1.618f64, String::from("goodbye"))
		};
	}
}
fn main() {
	let _a:Class1 = Class1::default_build();
	let c:(isize, f64, &str) = ((*SC).0,(*SC).1,(*SC).2);
	let d = (326, 1.618f64, String::from("goodbye"));
	let mut a:isize;
	let mut b:f64;
	let mut s:String;
	(a, b, s) = c;
	println!("{} {} {}", a, b, s);
	(a, b, s) = d;
	println!("{} {} {}", a, b, s);
}
<<<<<<<<<<<<<<<<<<<< WhileTest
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
