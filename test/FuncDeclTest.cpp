#include <iostream>
#include <string>

using namespace std;

int Func1(int a, bool b) noexcept {
	return b ? a : 0;
}
int main(int argc, char **argv) {
	int a = Func1(326, true);
	a = Func1(326, false);
	cout << a << endl;
	return 0;
}
