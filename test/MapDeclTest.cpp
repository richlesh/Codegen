#include "Utils.hpp"
#include <iostream>
#include <string>
#include <unordered_map>

using namespace Utils;
using namespace std;

unordered_map<string, int> a = {};
unordered_map<string, int> b = {};
unordered_map<string, int> c = {};
unordered_map<string, int> d = {};
unordered_map<string, int> e = {};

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
		b = a;
		c = unordered_map<string, int>{
			{"a", 1},
			{"b", 5},
			{"c", 9}};
		d = unordered_map<string, int>{};
		e = unordered_map<string, int>{};
	}
};
int main(int argc, char **argv) {
	const unordered_map<string, int> ma = {};
	const unordered_map<string, int> mb = ma;
	const unordered_map<string, int> mc = {
		{"a", 1},
		{"b", 2},
		{"c", 3}
	};
	const unordered_map<string, int> md = {
		{"a", 1},
		{"b", 5},
		{"c", 9}
	};
	cout << to_string(ma) << endl;
	cout << mb << endl;
	cout << mc << endl;
	cout << md << endl;
	return 0;
}
