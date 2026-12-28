#undef NDEBUG

#include <iostream>
#include <string>

using namespace std;

void Func1(double f) noexcept {
	if (f < 64.0) {
		cout << "Less" << endl;
	}
	if (f < 64.0) {
		cout << "Less" << endl;
	} else {
		cout << "Equal or More" << endl;
	}
	if (f < 64.0) {
		cout << "Less" << endl;
	} else if (f > 64.0) {
		cout << "More" << endl;
	} else {
		cout << "Equal" << endl;
	}
}
int main(int argc, char **argv) {
	double f = 32.0;
	Func1(f);
	f = 64.0;
	Func1(f);
	f = 65.0;
	Func1(f);
	return 0;
}
