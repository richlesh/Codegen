#![allow(dead_code)]

use std::error::Error;
use std::fmt::Display;
use std::sync::Arc;

pub fn debug(b:bool, msg:String, file:&str, line:u32) {
	if b { println!("Debug: {}({}) {}", file, line, msg); }
}

// https://fettblog.eu/rust-enums-wrapping-errors/
#[derive(Debug)]
pub enum CustomError { 
	GenericError(String),
	RuntimeError(String),
	NumberFormatError(String),
	InvalidArgument(String),
}

impl Display for CustomError {
    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        match self {
            CustomError::GenericError(msg) => 
                write!(f, "GenericError {}", msg),
            CustomError::RuntimeError(msg) => 
                write!(f, "RuntimeError {}", msg),
            CustomError::NumberFormatError(msg) => 
                write!(f, "NumberFormatError {}", msg),
            CustomError::InvalidArgument(msg) => 
                write!(f, "InvalidArgument {}", msg),
        }
    }
}

impl Error for CustomError {}

fn variant_eq<T>(a: &T, b: &T) -> bool {
    std::mem::discriminant(a) == std::mem::discriminant(b)
}

pub fn isCustomErrorType(ex:Arc<dyn std::error::Error>, which:CustomError) -> Option<Arc<dyn std::error::Error>> {
	if let Some(cError) = ex.downcast_ref::<CustomError>() {
		if variant_eq(cError, &which) {
			return Some(ex);
		} else {
			return None;
		}
	} else {
		return None;
	}
}

pub fn log_mod() {
    println!("my_module is imported and ready to go");
}

pub fn program_name() -> Option<String> {
    std::env::current_exe()
        .ok()?
        .file_name()?
        .to_str()?
        .to_owned()
        .into()
}

pub fn list_to_string<I, D>(iterable: I) -> String
where
    I: IntoIterator<Item = D>,
    D: Display,
{
    let mut iterator = iterable.into_iter();

    let head = match iterator.next() {
        None => return String::from("[]"),
        Some(x) => format!("[{}", x),
    };
    let body = iterator.fold(head, |a, v| format!("{}, {}", a, v));
    format!("{}]", body)
}
