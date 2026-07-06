/******************************************************************************
 * This program demonstrates the Stack ADT
 * 
 * Copyright © 2021 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
mod utils;

struct IntegerStack {
// Internal representation for the stack is a list
	stack:Vec<isize>,

}
impl IntegerStack {
	fn new() -> IntegerStack {
		IntegerStack {
			stack: Vec::new()
		}
	}
	fn pop(&mut self) -> Result<isize, utils::CustomError> {
		if self.stack.len() == 0 {
			return Err(utils::CustomError::RuntimeError("Can't pop on empty stack!".to_string()));
		}
		return Ok(self.stack.pop().unwrap());
	}
	fn push(&mut self, value:isize) -> () {
		self.stack.push(value);
	}
	fn peek(&mut self) -> Result<isize, utils::CustomError> {
		if self.stack.len() == 0 {
			return Err(utils::CustomError::RuntimeError("Can't peek on empty stack!".to_string()));
		}
		return Ok(self.stack[self.stack.len() - 1]);
	}
}

fn main() {
	let mut stack:IntegerStack = IntegerStack::new();
	{
		let mut x:isize = 1;
		while x <= 10 {
			stack.push(x);
			x += 1;
		}
	}
	match (|| -> Result<(), utils::CustomError>{
		println!("{}", stack.peek()?);
		{
			let mut _x:isize = 1;
			while _x <= 11 {
				println!("{}", stack.pop()?);
				_x += 1;
			}
		}
		return Ok(());
	})() {
		Ok(()) => {},
		Err(ex) => {
			match ex {
				utils::CustomError::RuntimeError(ex) => {
					println!("{}", ex);
				}
				_ => {
					println!("Unknown Exception!");
				}
			}
		}
	};
}

