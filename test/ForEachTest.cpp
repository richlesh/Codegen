#undef NDEBUG

#include <iostream>
#include <string>
#include <vector>

using namespace std;

int main(int argc, char **argv) {
	const vector<int> v = {1, 2, 3, 4};
	string const s = "Hello";
	for (int i : v) {
		cout << i << endl;
	}
	for (auto i : v) {
		cout << i << endl;
	}
	for (auto c : s) {
		cout << c << endl;
	}
	return 0;
}
