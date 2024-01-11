#include <iostream>
#include <string>

using namespace std;

int i = 32, j = -64, k;
class Class1 {
public:
	static string const s;
	static string const t;
	static string const u;
};
const string Class1::s = "";
const string Class1::t = "hello";
const string Class1::u = "bye";
int main(int argc, char **argv) {
	double const f = 32.0, g = 0, h = -128.0;
	cout << f << " " << g << " " << h << endl;
	return 0;
}
