#undef NDEBUG

#include <iostream>
#include <string>

using namespace std;

int main(int argc, char **argv) {
	int i;
	for (i = 0; i <= 10; ++i) {
		cout << i << endl;
	}
	for (long j = 0; j < 10; j += 2) {
		cout << j << endl;
	}
	for (double d = 0.0; d < 10.0; ++d) {
		cout << d << endl;
	}
	for (i = 0; i < 10; ++i) {
		if (i == 5) {
			break;
		}
		cout << i << endl;
	}
	for (long j = 10; j > 0; --j) {
		if (i == 5) {
			continue;
		}
		cout << j << endl;
	}
	return 0;
}
