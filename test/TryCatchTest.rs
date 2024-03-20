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
			if let Some(_ex) = utils::isCustomErrorType(ex.clone(), utils::CustomError::InvalidArgumentError("".to_string())){
				println!("Invalid Argument Exception");
			} else if let Some(_ex) = utils::isCustomErrorType(ex.clone(), utils::CustomError::RuntimeError("".to_string())){
				println!("Runtime Exception");
			} else if let Some(_ex) = utils::isCustomErrorType(ex.clone(), utils::CustomError::GenericError("".to_string())){
				println!("Basic Exception");
			} else {
				println!("... Exception");
			}
		}
	};
}
