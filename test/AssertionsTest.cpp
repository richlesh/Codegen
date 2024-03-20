#undef NDEBUG

#include "Utils.hpp"
#include <cmath>
#include <iostream>
#include <string>

using namespace std;

double testfunc(double i) noexcept {
	double const j = sqrt(i);
	return j;
}
int main(int argc, char **argv) {
	double i = 3.0;
	i = testfunc(i);
	cout << i << endl;
	assertion(i > 0.0, "i > 0.0");
	invariant(i > 0.0, "i > 0.0");
	precondition(i > 0.0, "i > 0.0");
	postcondition(i > 0.0, "i > 0.0");
	assertion(i < 0.0, "i must be negative!");
	return 0;
}
