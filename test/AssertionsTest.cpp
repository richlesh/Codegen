#define NDEBUG

#include "Utils.hpp"
#include <cmath>
#include <iostream>
#include <string>

using namespace std;

double testfunc(double i) noexcept {
	precondition(i >= 0.0, "Sqrt arg must be non-negative!");
	double j;
	j = sqrt(i);
	postcondition(j >= 0.0, "Sqrt result must be non-negative!");
	return j;
}
int main(int argc, char **argv) {
	double i = 3.0;
	invariant(i == 3.0, "i == 3.0");
	i = testfunc(i);
	assertion(i <= 3.0, "i <= 3.0");
	cout << i << endl;
	return 0;
}
