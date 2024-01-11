#include "Utils.hpp"
#include <iostream>
#include <string>
#include <tuple>

using namespace Utils;
using namespace std;

tuple<int, double, string> c = make_tuple(1, 3.1415, "hello");
tuple<int, double, string> d = make_tuple(1, 3.1415, "hello");

class Class1 {
	tuple<int, double, string> c = make_tuple(1, 3.1415, "hello");
	tuple<int, double, string> d = make_tuple(326, 1.618, "goodbye");
};
int main(int argc, char **argv) {
	const tuple<int, double, string> c = make_tuple(1, 3.1415, "hello");
	const tuple<int, double, string> d = make_tuple(326, 1.618, "goodbye");
	int a;
	double b;
	string s;
	cout << to_string(c) << endl;
	tie(a, b, s) = c;
	cout << a << " " << b << " " << s << endl;
	cout << d << endl;
	tie(a, b, s) = d;
	cout << a << " " << b << " " << s << endl;
	return 0;
}
