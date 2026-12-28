#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
use std::sync::atomic::AtomicI16;
use std::sync::atomic::AtomicI64;
use std::sync::atomic::AtomicIsize;
use std::sync::atomic::AtomicU8;
use std::sync::atomic::Ordering;

static Class1_pi:AtomicIsize = AtomicIsize::new(3);
static Class1_s:AtomicU8 = AtomicU8::new(40);
static Class1_t:AtomicI16 = AtomicI16::new(326);
static Class1_u:AtomicI64 = AtomicI64::new(3261963);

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
	println!("{} {} {}", Class1_s.load(Ordering::Relaxed), Class1_t.load(Ordering::Relaxed), Class1_u.load(Ordering::Relaxed));
	println!("{} {} {} {}", i, j, k, m);
	println!("{} {} {} {}", f, g, h, Class1_pi.load(Ordering::Relaxed));
}
