#undef NDEBUG

#include <iostream>
#include <string>

using namespace std;

void Func1(int i) noexcept {
	switch (i) {
		case 1:
			cout << 1 << endl;
			break;
		case 2:
			cout << 2 << endl;
			break;
	}
}
void Func2(char c) noexcept {
	switch (c) {
		case 'A':
		case 'B':
		case 'C':
			cout << "ABC" << endl;
			break;
		case 'D':
		case 'E':
		case 'F':
			cout << "DEF" << endl;
			break;
		default:
			cout << "Default" << endl;
			break;
	}
}
void Func3(string s) noexcept {
	if (s == "Hello") {
		cout << "Hello" << endl;
	} else if (s == "Goodbye" || s == "Adios") {
		cout << "Chao" << endl;
	} else {
		cout << "Default" << endl;
	}
}
int main(int argc, char **argv) {
	int i = 1;
	Func1(i);
	i = 2;
	Func1(i);
	char c = 'A';
	Func2(c);
	c = 'B';
	Func2(c);
	c = 'C';
	Func2(c);
	Func2('D');
	Func2('E');
	Func2('F');
	Func2('G');
	string s = "Hello";
	Func3(s);
	s = "Adios";
	Func3(s);
	Func3("Nothing");
	return 0;
}
