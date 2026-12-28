/******************************************************************************
 * This program demonstrates regular expressions.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#![allow(dead_code)]
#![allow(non_snake_case)]
#![allow(non_upper_case_globals)]
#[macro_use]
mod utils;
use regex::Regex;
use regex::RegexBuilder;

fn main() {
	const s:&str = "Four score and seven years ago...";
	let mut reggie:Regex = RegexBuilder::new(r"S.*E").case_insensitive(true).build().unwrap();
	println!("Match 1: {}", utils::regex_search(reggie, s));
	println!("Match 2: {}", utils::regex_search(Regex::new(r"\bs.*e\b").unwrap(), s));
	println!("Match 3: {}", utils::regex_search(RegexBuilder::new(r"S...E").case_insensitive(true).build().unwrap(), s));
	println!("Match 4: {}", utils::regex_search(Regex::new(r"b.d").unwrap(), s));

	let mut subgroups:Vec<String> = Vec::new();
	reggie = Regex::new(r"(\w+)\s*(\w+)").unwrap();
	subgroups = utils::regex_find_first(reggie, s);
	println!("Find First (with subgroups): {}", list_to_string!(subgroups));
	subgroups = utils::regex_find_first(Regex::new(r"(\w+)\s*(\w+)").unwrap(), s);
	println!("Find First (with subgroups): {}", list_to_string!(subgroups));

	let mut matches:Vec<String> = Vec::new();
	reggie = RegexBuilder::new(r"[ABC]").case_insensitive(true).build().unwrap();
	matches = utils::regex_find_all(reggie, s);
	println!("Find All: (matches only){}", list_to_string!(matches));
	matches = utils::regex_find_all(Regex::new(r"\w+").unwrap(), s);
	println!("Find All: (matches only){}", list_to_string!(matches));

	reggie = Regex::new(r"\.").unwrap();
	println!("Replace First 1: {}", utils::regex_replace_first(reggie, s, "!"));
	println!("Replace First 2: {}", utils::regex_replace_first(Regex::new(r"\b...\b").unwrap(), s, "???"));
	println!("Replace First 3: {}", utils::regex_replace_first(RegexBuilder::new(r"A.O").case_insensitive(true).build().unwrap(), s, "???"));
	println!("Replace First 4: {}", utils::regex_replace_first(Regex::new(r"(\w+) (\w+)").unwrap(), s, "$2 $1"));

	reggie = Regex::new(r"\.").unwrap();
	println!("Replace All 1: {}", utils::regex_replace_all(reggie, s, "?"));
	println!("Replace All 2: {}", utils::regex_replace_all(Regex::new(r"(\w+) (\w+)").unwrap(), s, "$2 $1"));

	reggie = Regex::new(r" ").unwrap();
	println!("Split 1: {}", list_to_string!(utils::regex_split(reggie, s)));
	println!("Split 2: {}", list_to_string!(utils::regex_split(Regex::new(r"[eo]").unwrap(), s)));
	println!("Split 3: {}", list_to_string!(utils::regex_split(Regex::new(r"\s").unwrap(), s)));
	println!("Split 4: {}", list_to_string!(utils::regex_split(Regex::new(r"\W+").unwrap(), s)));
}

