/******************************************************************************
 * This program demonstrates regular expressions.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#undef NDEBUG

#include "Utils.hpp"
#include <iostream>
#include <regex>
#include <string>
#include <vector>

using namespace std::regex_constants;
using namespace std;

int main(int argc, char **argv) {
	string const s = "Four score and seven years ago...";
	regex reggie("S.*E", ECMAScript | icase);
	cout << "Match 1: " << regex_search(s, reggie) << endl;
	cout << "Match 2: " << regex_search(s, regex("\\bs.*e\\b")) << endl;
	cout << "Match 3: " << regex_search(s, regex("S...E", ECMAScript | icase)) << endl;
	cout << "Match 4: " << regex_search(s, regex("b.d")) << endl;

	vector<string> subgroups = {};
	reggie = regex("(\\w+)\\s*(\\w+)");
	subgroups = Utils::regex_findfirst(reggie, s);
	cout << "Find First (with subgroups): " << Utils::to_string(subgroups) << endl;
	subgroups = Utils::regex_findfirst(regex("(\\w+)\\s*(\\w+)"), s);
	cout << "Find First (with subgroups): " << Utils::to_string(subgroups) << endl;

	vector<string> matches = {};
	reggie = regex("[ABC]", ECMAScript | icase);
	matches = Utils::regex_findall(reggie, s);
	cout << "Find All: (matches only)" << Utils::to_string(matches) << endl;
	matches = Utils::regex_findall(regex("\\w+"), s);
	cout << "Find All: (matches only)" << Utils::to_string(matches) << endl;

	reggie = regex("\\.");
	cout << "Replace First 1: " << std::regex_replace(s, reggie, "!", regex_constants::format_first_only) << endl;
	cout << "Replace First 2: " << std::regex_replace(s, regex("\\b...\\b"), "???", regex_constants::format_first_only) << endl;
	cout << "Replace First 3: " << std::regex_replace(s, regex("A.O", ECMAScript | icase), "???", regex_constants::format_first_only) << endl;
	cout << "Replace First 4: " << std::regex_replace(s, regex("(\\w+) (\\w+)"), "$2 $1", regex_constants::format_first_only) << endl;

	reggie = regex("\\.");
	cout << "Replace All 1: " << std::regex_replace(s, reggie, "?") << endl;
	cout << "Replace All 2: " << std::regex_replace(s, regex("(\\w+) (\\w+)"), "$2 $1") << endl;

	reggie = regex(" ");
	cout << "Split 1: " << Utils::to_string(Utils::split(reggie, s)) << endl;
	cout << "Split 2: " << Utils::to_string(Utils::split(regex("[eo]"), s)) << endl;
	cout << "Split 3: " << Utils::to_string(Utils::split(regex("\\s"), s)) << endl;
	cout << "Split 4: " << Utils::to_string(Utils::split(regex("\\W+"), s)) << endl;
	return 0;
}

