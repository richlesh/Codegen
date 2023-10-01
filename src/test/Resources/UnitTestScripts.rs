<<<<<<<<<<<<<<<<<<<< File
<<<<<<<<<<<<<<<<<<<< Comments
// This is a comment
/******************************************************************************
 * This is a
 * multi-line
 * comment
 *****************************************************************************/
<<<<<<<<<<<<<<<<<<<< ScalarDecl
static mut i:isize = 32, j:isize = -64, k:isize = 0;
struct Class1 {
}
impl Class1 {
}
static Class1_s:String, Class1_t:&str = "hello", Class1_u:&str = "bye";
fn main() {
	let mut f:f64 = 32.0f64, g:f64 = 0.0, h:f64 = -128.0f64;
}
<<<<<<<<<<<<<<<<<<<< ListDecl
static mut a:Vec<isize> = Vec::with_capacity(32);
static mut b:Vec<isize> = a;
static mut c:Vec<isize> = vec![1, 2, 3, 4];
static mut d:Vec<isize> = vec![1, 5, 9];
static mut e:Vec<isize> = Vec::new();

struct Class1 {
	let mut a:Vec<isize> = Vec::with_capacity(32);
	let mut b:Vec<isize> = self.a;
	let mut c:Vec<isize> = vec![1, 2, 3, 4];
	let mut d:Vec<isize> = vec![1, 5, 9];
	let mut e:Vec<isize> = Vec::new();
}
impl Class1 {
}
fn main() {
	let mut a:Vec<isize> = Vec::with_capacity(32);
	let mut b:Vec<isize> = a;
	let mut c:Vec<isize> = vec![1, 2, 3, 4];
	let mut d:Vec<isize> = vec![1, 5, 9];
	let mut e:Vec<isize> = Vec::new();
}
<<<<<<<<<<<<<<<<<<<< MapDecl
use std::collections::HashMap;

static mut a:HashMap<String, isize> = HashMap::new();
static mut b:HashMap<String, isize> = a;
static mut c:HashMap<String, isize> = [
	{"a", 1},
	{"b", 2},
	{"c", 3}
];
static mut d:HashMap<String, isize> = [
	{"a", 1},
	{"b", 5},
	{"c", 9}
];

struct Class1 {
	let mut a:HashMap<String, isize> = HashMap::new();
	let mut b:HashMap<String, isize> = self.a;
	let mut c:HashMap<String, isize> = [
		{"a", 1},
		{"b", 2},
		{"c", 3}
	];
	let mut d:HashMap<String, isize> = [
		{"a", 1},
		{"b", 5},
		{"c", 9}
	];
}
impl Class1 {
}
fn main() {
	let mut a:HashMap<String, isize> = HashMap::new();
	let mut b:HashMap<String, isize> = a;
	let mut c:HashMap<String, isize> = [
		{"a", 1},
		{"b", 2},
		{"c", 3}
	];
	let mut d:HashMap<String, isize> = [
		{"a", 1},
		{"b", 5},
		{"c", 9}
	];
}
<<<<<<<<<<<<<<<<<<<< TupleDecl
static mut c = (1, 3.1415f64, "hello");
static mut d = (1, 3.1415f64, "hello");

struct Class1 {
	let mut c = (1, 3.1415f64, "hello");
	let mut d = (1, 3.1415f64, "hello");
}
impl Class1 {
}
fn main() {
	let mut c = (1, 3.1415f64, "hello");
	let mut d = (1, 3.1415f64, "hello");
	let mut a:isize = 0;
	let mut b:f64 = 0.0;
	let mut s:&str = "";
	tie(a, b, s) = c;
}
<<<<<<<<<<<<<<<<<<<< ClassDecl
struct Class1 {
	enum Color {
		RED,
		GREEN,
		BLUE
	}
// comment 1
	s:String,
/******************************************************************************
 * 		line 1
 * 		line 2
 * 		line 3
 *****************************************************************************/
	i:isize = 326,
}
impl Class1 {
	fn new(x:isize, s:&str) -> Class1 {
		self.i = x;
		self.s = s;
	}
	fn getInt(&mut self) -> isize {
		return self.i;
	}
	fn getString(&mut self) -> String {
		return self.s;
	}
}
fn main() {
	let mut o:Class1 = Class1::new(3, "Hello");
	let mut a:isize = o.getInt();
	let mut s:String = o.getString();
	delete o;
}
<<<<<<<<<<<<<<<<<<<< FuncDecl
fn Func1(a:isize, b:bool) -> isize {
	return if b { a } else { 0 };
}
fn main() {
	let mut a:isize = Func1(326, true);
	a = Func1(326, false);
}
<<<<<<<<<<<<<<<<<<<< Case
static AN_INT_CONST:isize = 3;
fn func1_and_func2(an_int:isize, a_bool:bool) -> isize {
	return if a_bool { an_int } else { 0 };
}
enum ColorRedGreenBlue {
	RedGreen,
	GreenBlue,
	BlueGreen
}
struct ClassOneTwo {
	a_string_member:String,
	an_int_member:isize = 326,
}
impl ClassOneTwo {
	fn new(x_arg:isize, s_arg:&str) -> ClassOneTwo {
		self.an_int_member = x_arg;
		self.s = s_arg;
	}
	fn get_int(&mut self) -> isize {
		return self.an_int_member;
	}
	fn get_string(&mut self) -> String {
		return self.a_string_member;
	}
}
fn main() {
	let mut abc_def:isize = func1_and_func2(326, true);
	abc_def = func1_and_func2(326, false);
	abc_def = AN_INT_CONST;
	let mut an_object:ClassOneTwo = ClassOneTwo::new(3, "Hello");
	let mut an_int:isize = an_object.get_int();
	let mut a_string:String = an_object.get_string();
	delete an_object;
	let mut color_red_green_blue:ColorRedGreenBlue = ColorRedGreenBlue.GreenBlue;
}
<<<<<<<<<<<<<<<<<<<< Print
static mut i:isize = 32, j:isize = -64;
fn main() {
	let mut f:f64 = 32.0f64, h:f64 = -128.0f64;
	let mut s:&str = "Hello";
	print!("{}{}", i, j);
	println!("{}{}", f, h);
	println!("{}", s);
	print!("{}{}{}", i, s, f);
	println!("");
	print!("{}{}{}", s, h, j);
	println!("");
	i = 64;
	j = 128;
	println!("{}{}Goodbye", i, j);
	println!("Goodbye{}{}", h, f);
}
<<<<<<<<<<<<<<<<<<<< If
fn main() {
	let mut f:f64 = 32.0f64;
	if f < 64 {
		println!("Less");
	}
	if f < 64 {
		println!("Less");
	} else {
		println!("Equal or More");
	}
	if f < 64 {
		println!("Less");
	} else if f > 64 {
		println!("More");
	} else {
		println!("Equal");
	}
}
<<<<<<<<<<<<<<<<<<<< Eval
fn main() {
	println!("True");
	println!("2");
	println!("2");
	println!("!2");
	println!("3");
}
<<<<<<<<<<<<<<<<<<<< While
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
<<<<<<<<<<<<<<<<<<<< For
fn main() {
	let mut i:isize = 10;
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
		let mut d:f64 = 0.0f64;
		while d < 10.0f64 {
			println!("{}", d);
			d += 1.0;
		}
	}
	i = 0;
	while i < 10 {
		println!("{}", i);
		if i == 5 {
			break;
		}
		i += 1;
	}
	{
		let mut j:i64 = 10;
		while j > 0 {
			println!("{}", j);
			if i == 5 {
				continue;
			}
			j -= 1;
		}
	}
}
<<<<<<<<<<<<<<<<<<<< ForEach
fn main() {
	let mut i:isize = 10;
	let mut v:Vec<isize> = vec![1, 2, 3, 4];
	let mut s:&str = "Hello";
	for i in v {
		println!("{}", i);
	}
	for i in v {
		println!("{}", i);
	}
	for c in s.chars() {
		println!("{}", c);
	}
}
<<<<<<<<<<<<<<<<<<<< Switch
fn main() {
	let mut i:isize = 10;
	let mut c:char = 'A';
	let mut s:&str = "Hello";
	match i {
		1 => {
			i += 1;
		}
		2 => {
			i += 2;
		}
	}
	match c {
		'A'|'B'|'C' => {
			i += 1;
		}
		'D'|'E'|'F' => {
			i += 2;
		}
		_ => {
			i += 3;
		}
	}
	match s {
		"Hello" => {
			i += 1;
		}
		"Goodbye"|"Adios" => {
			i += 2;
		}
		_ => {
			i += 3;
		}
	}
}
<<<<<<<<<<<<<<<<<<<< TryCatch
mod utils;
use std::error;
use std::sync::Arc;

fn func(i:isize) -> Result<isize, Arc<dyn error::Error>> {
	if i < 0 {
		return Err(Arc::new(utils::CustomError("message".to_string())));
	}
	return sqrt(i);
}
fn main() {
	let mut i:isize = 3;
	match (|| -> Result<(), Arc<dyn error::Error>>{
		i = func(i)?;
		println!("{}", i);
		return Ok(());
	})() {
		Ok(()) => {},
		Err(ex) => {
			if let Some(ex) = utils::isCustomErrorType(ex.clone(), utils::CustomError::RuntimeError("".to_string())){
				println!("Runtime Exception");
			} else {
				println!("Runtime Exception");
			}
		}
	};
}
<<<<<<<<<<<<<<<<<<<< Asssertions
fn func(i:isize) -> isize {
	assert!(i >= 0, "Sqrt arg must be non-negative!");
	let mut j:isize = 0;
	j = sqrt(i);
	assert!(j >= 0, "Sqrt result must be non-negative!");
	return j;
}
fn main() {
	let mut i:isize = 3;
	assert!(i == 3, "i == 3");
	i = func(i);
	assert!(i <= 3, "i <= 3");
	println!("{}", i);
}
<<<<<<<<<<<<<<<<<<<<
