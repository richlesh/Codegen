#include <iostream>
#include <string>

using namespace std;

int i = 32, j = -64;
int main(int argc, char **argv) {
	double const f = 32.0, h = -128.0;
	string const s = "Hello";
	cout << i << j;
	cout << f << h << endl;
	cout << s << endl;
	cout << i << s << f;
	cout << endl;
	cout << s << h << j;
	cout << endl;
	i = 64;
	j = 128;
	cout << i << j << "Goodbye" << endl;
	cout << "Goodbye" << h << f << endl;
	return 0;
}
