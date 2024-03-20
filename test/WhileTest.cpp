#undef NDEBUG

#include <iostream>
#include <string>

using namespace std;

int main(int argc, char **argv) {
	int i = 10;
	while (i > 0) {
		cout << i << endl;
		--i;
	}
	do {
		cout << i << endl;
		++i;
	} while (i < 10);
	return 0;
}
