#undef NDEBUG

#include <iostream>
#include <string>

using namespace std;

static int const i = 32;
static int const j = -64;
static int const k = 60 * 60 * 24;
static int const m = 326 / 2;
class Class1 {
public:
	static int pi;
	static unsigned char s;
	static short t;
	static long u;
};
int Class1::pi = 3;
unsigned char Class1::s = 40;
short Class1::t = 326;
long Class1::u = 3261963;
int main(int argc, char **argv) {
	double const f = 32.0;
	double const g = 0.0;
	double const h = -128.0;
	cout << Class1::s << " " << Class1::t << " " << Class1::u << endl;
	cout << i << " " << j << " " << k << " " << m << endl;
	cout << f << " " << g << " " << h << " " << Class1::pi << endl;
	return 0;
}
