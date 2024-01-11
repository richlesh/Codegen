#include <iostream>
#include <string>

using namespace std;

int main(int argc, char **argv) {
	double const f = 32.0;
	if (f < 64) {
		cout << "Less" << endl;
	}
	if (f < 64) {
		cout << "Less" << endl;
	} else {
		cout << "Equal or More" << endl;
	}
	if (f < 64) {
		cout << "Less" << endl;
	} else if (f > 64) {
		cout << "More" << endl;
	} else {
		cout << "Equal" << endl;
	}
	return 0;
}
