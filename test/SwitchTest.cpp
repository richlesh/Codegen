#include <iostream>
#include <string>

using namespace std;

int main(int argc, char **argv) {
	int i = 10;
	char const c = 'A';
	string const s = "Hello";
	switch (i) {
		case 1:
			++i;
			break;
		case 2:
			i += 2;
			break;
	}
	switch (c) {
		case 'A':
		case 'B':
		case 'C':
			++i;
			break;
		case 'D':
		case 'E':
		case 'F':
			i += 2;
			break;
		default:
			i += 3;
			break;
	}
	if (s == "Hello") {
		++i;
	} else if (s == "Goodbye" || s == "Adios") {
		i += 2;
	} else {
		i += 3;
	}
	return 0;
}
