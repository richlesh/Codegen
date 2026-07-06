/******************************************************************************
 * This program encrypts/decrypts a file using the AES block cipher with block chaining.
 * 
 * Copyright © 2024 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
mod utils;
use std::env;
use std::fs;
use std::io::Read;
use std::io::Write;
use std::process;

// Key should be 32 bytes;
fn decrypt_file(input_file:&str, output_file:&str, key:&str) -> Result<(), utils::CustomError> {
	println!("Input: {}", input_file);
	println!("Output: {}", output_file);

	let mut w:[u8; 240] = [0; 240];

	let mut ifh:fs::File = fs::File::open(input_file)?;

	let mut ofh:fs::File = fs::File::create(output_file)?;

	let mut cipher_text:[u8; 16] = [0; 16];
	let mut plain_text:[u8; 16] = [0; 16];
	let mut prev:[u8; 16] = [0; 16];

	println!("Getting filesize...");
	let mut file_size:i64 = fs::metadata(input_file).expect("Error getting file metadata").len() as i64;
	println!("File size: {}", file_size);
	let mut count:usize = ifh.read(&mut prev)?;
	file_size -= (count) as i64;
	println!("File size: {}", file_size);
	ofh.write(&prev[..count])?;
	while file_size >= 16 {
		count = ifh.read(&mut prev)?;
		file_size -= (count) as i64;
		println!("File size: {}", file_size);
		ofh.write(&prev[..count])?;
	}
	if file_size > 0 {
		 = ifh.read(&mut prev)?;
		ofh.write(&prev[..count])?;
	}

	println!("Done");
	return Ok(());
}

fn main() {
	let args: Vec<String> = env::args().collect();
	if args.len() != 5 {
		println!("Syntax: {} {{fromFilespec}} {{toFilespec}} {{E|D}} {{password}}", utils::program_name().expect("program name should not be empty!"));
		process::exit(1);
	}
	let mut from_filespec:&str = &args[1];
	let mut to_filespec:&str = &args[2];
	let mut mode:&str = &args[3];
	let mut password:&str = &args[4];

	match (|| -> Result<(), utils::CustomError>{
		if mode.to_string() == "E".to_string() {
			decrypt_file(from_filespec, to_filespec, password)?;
		} else if mode.to_string() == "D".to_string() {
			decrypt_file(from_filespec, to_filespec, password)?;
		} else {
			println!("Bad mode. Only E|D allowed.");
		}
		return Ok(());
	})() {
		Ok(()) => {},
		Err(ex) => {
			match ex {
				utils::CustomError::IOError(ex) => {
					println!("Error: {}", format!("{}", ex));
				}
				_ => {
					println!("{}", ex);
				}
			}
		}
	};
}

