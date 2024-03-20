#undef NDEBUG

#include "Utils.hpp"
#include <iostream>
#include <string>
#include <unordered_map>

using namespace Utils;
using namespace std;

static const unordered_map<string, int> sa = {};
static const unordered_map<string, int> sb = {};
static const unordered_map<string, int> sc = {};
static const unordered_map<string, int> sd = {};
static const unordered_map<string, int> se = {};

class Class1 {
private:
	unordered_map<string, int> a = {};
	unordered_map<string, int> b = {};
	unordered_map<string, int> c = {};
	unordered_map<string, int> d = {};
	unordered_map<string, int> e = {};
public:
	Class1() noexcept {
		a = unordered_map<string, int>{
			{"a", 1},
			{"b", 2},
			{"c", 3}};
		b = unordered_map<string, int>{
			{"d", 1},
			{"e", 2},
			{"f", 3}};
		c = unordered_map<string, int>{
			{"g", 1},
			{"h", 5},
			{"i", 9}};
		d = unordered_map<string, int>{};
		e = unordered_map<string, int>{};
	}
};
int main(int argc, char **argv) {
	unordered_map<string, int> ma = {};
	ma["red"] = 1;
	ma["blue"] = 2;
	unordered_map<string, int> mb = ma;
	mb["yellow"] = 3;
	const unordered_map<string, int> mc = {
		{"g", 1},
		{"h", 2},
		{"i", 3}
	};
	const unordered_map<string, int> md = {
		{"j", 1},
		{"k", 5},
		{"l", 9}
	};
	cout << Utils::to_string(ma) << endl;
	cout << Utils::to_string(mb) << endl;
	cout << Utils::to_string(mc) << endl;
	cout << Utils::to_string(md) << endl;
	cout << mb.at("blue") << endl;
	cout << (mb.count("green") ? "TRUE" : "FALSE") << endl;
	return 0;
}
