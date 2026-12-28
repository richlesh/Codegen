#undef NDEBUG

#include "Utils.hpp"
#include <iostream>
#include <string>
#include <tuple>

using namespace Utils;
using namespace std;

static const tuple<int, double, string> SC = make_tuple(1, 3.1415, "hello");
static const tuple<int, double, string> SD = make_tuple(326, 1.618, "goodbye");

class Class1 {
private:
	tuple<int, double, string> c;
	tuple<int, double, string> d;
public:
	Class1() noexcept {
		c = make_tuple(1, 3.1415, "hello");
		d = make_tuple(326, 1.618, "goodbye");
	}
};
int main(int argc, char **argv) {
	const tuple<int, double, string> c = SC;
	const tuple<int, double, string> d = make_tuple(326, 1.618, "goodbye");
	int a;
	double b;
	string s;
	cout << Utils::to_string(c) << endl;
	tie(a, b, s) = c;
	cout << a << " " << b << " " << s << endl;
	cout << Utils::to_string(d) << endl;
	tie(a, b, s) = d;
	cout << a << " " << b << " " << s << endl;
	return 0;
}
