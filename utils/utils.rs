#![allow(dead_code)]
#![allow(unused_macros)]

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
	InvalidArgumentError(String),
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
            CustomError::InvalidArgumentError(msg) => 
                write!(f, "InvalidArgumentError {}", msg),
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
    println!("utils is imported and ready to go");
}

pub fn program_name() -> Option<String> {
    std::env::current_exe()
        .ok()?
        .file_name()?
        .to_str()?
        .to_owned()
        .into()
}

macro_rules! list_to_string {
    ($map:expr) => {
    	{
            let mut result = String::new();
            for value in $map.iter() {
                result.push_str(&format!("{}, ", value));
            }
            if !result.is_empty() {
                result.pop(); // remove trailing comma and space
                result.pop();
            }
            format!("[{0}]", result)
    	}
	};
}

macro_rules! map_to_string {
    ($map:expr) => {
        {
            let mut result = String::new();
            for (key, value) in $map.iter() {
                result.push_str(&format!("{}: {}, ", key, value));
            }
            if !result.is_empty() {
                result.pop(); // remove trailing comma and space
                result.pop();
            }
            format!("{{{0}}}", result)
        }
    };
}

// Allows enums to have a string context
macro_rules! enum_str {
    (enum $name:ident {
        $($variant:ident = $val:expr),*,
    }) => {
        enum $name {
            $($variant = $val),*
        }

        impl $name {
            fn name(&self) -> &'static str {
                match self {
                    $($name::$variant => stringify!($variant)),*
                }
            }
        }
    };
}

