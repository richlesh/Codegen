#undef NDEBUG

#include <iostream>
#include <string>

using namespace std;

static int const i = 32;
static int const j = -64;
int main(int argc, char **argv) {
	bool const b = true;
	bool const B = false;
	double const f = 32.0;
	double const h = -128.0;
	string const s = "Hello";
	cout << (b ? "TRUE" : "FALSE") << " " << (B ? "TRUE" : "FALSE") << endl;
	cout << i << " " << j;
	cout << f << " " << h << endl;
	cout << s << endl;
	cout << i << " " << s << " " << f;
	cout << endl;
	cout << s << " " << h << " " << j;
	cout << endl;
	cout << i << " " << j << " " << "Goodbye" << endl;
	cout << "Goodbye" << " " << h << " " << f << endl;
	return 0;
}
