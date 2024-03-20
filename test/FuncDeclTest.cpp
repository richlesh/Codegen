#undef NDEBUG

#include <iostream>
#include <string>

using namespace std;

int Func1(int a, bool b) noexcept {
	return b ? a : 0;
}
string Func2(string s) noexcept {
	return s + string("!");
}
int main(int argc, char **argv) {
	int a = Func1(326, true);
	cout << a << endl;
	a = Func1(326, false);
	cout << a << endl;
	string const s = "Hello";
	string const s2 = Func2(s);
	string const s3 = Func2("Goodbye");
	cout << s2 << endl;
	cout << s3 << endl;
	return 0;
}
