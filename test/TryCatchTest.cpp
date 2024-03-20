#undef NDEBUG

#include <cmath>
#include <iostream>
#include <string>

using namespace std;

double testfunc(double i) {
	if (i < 0.0) {
		throw invalid_argument("message");
	}
	return sqrt(i);
}
int main(int argc, char **argv) {
	double i = 3.0;
	try {
		i = testfunc(i);
		cout << i << endl;
	} catch (invalid_argument ex) {
		cout << "Invalid Argument Exception" << endl;
	} catch (runtime_error ex) {
		cout << "Runtime Exception" << endl;
	} catch (exception ex) {
		cout << "Basic Exception" << endl;
	} catch (...) {
		cout << "... Exception" << endl;
	}
	return 0;
}
