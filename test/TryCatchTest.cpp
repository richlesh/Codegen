#include <cmath>
#include <iostream>
#include <string>

using namespace std;

double testfunc(double i) {
	if (i < 0) {
		throw exception();
	}
	return sqrt(i);
}
int main(int argc, char **argv) {
	double i = 3;
	try {
		i = testfunc(i);
		cout << i << endl;
	} catch (runtime_error ex) {
		cout << "Runtime Exception" << endl;
	} catch (exception ex) {
		cout << "Basic Exception" << endl;
	} catch (...) {
		cout << "... Exception" << endl;
	}
	return 0;
}
