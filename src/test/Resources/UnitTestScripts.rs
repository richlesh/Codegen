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
static mut Class1_s:String, Class1_t:&str = "hello", Class1_u:&str = "bye";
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
<<<<<<<<<<<<<<<<<<<<
