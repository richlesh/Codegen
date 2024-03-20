#undef NDEBUG

#include "Utils.hpp"
#include <iostream>
#include <string>
#include <vector>

using namespace Utils;
using namespace std;

static const vector<int> SA = {1, 2, 3};
static const vector<int> SB = SA;
static const vector<int> SC = {1, 4, 9};
static const vector<int> SD(10);
static const vector<int> SE = {};

class Class1 {
private:
	vector<int> ma = {};
	vector<int> mb = {};
	vector<int> mc = {};
public:
	Class1() noexcept {
		ma = vector<int>{};
		mb = vector<int>{1, 2, 3, 4};
		mc = vector<int>{1, 5, 9};
	}
};
int main(int argc, char **argv) {
	vector<int> a(16);
	Utils::push(a, 10);
	Utils::push(a, 20);
	Utils::push(a, 30);
	Utils::pop(a);
	vector<int> b = a;
	const vector<int> c = {1, 2, 3, 4};
	const vector<int> d = {1, 4, 9, 16};
	const vector<int> e = {};
	vector<int> f = a;

	b[0] = 1;
	b[1] = 2;
	f[0] = 3;
	cout << Utils::to_string(SA) << endl;
	cout << Utils::to_string(SB) << endl;
	cout << Utils::to_string(SC) << endl;
	cout << Utils::to_string(SD) << endl;
	cout << Utils::to_string(SE) << endl;

	cout << Utils::to_string(a) << endl;
	cout << Utils::to_string(b) << endl;
	cout << Utils::to_string(c) << endl;
	cout << Utils::to_string(d) << endl;
	cout << Utils::to_string(e) << endl;
	cout << Utils::to_string(f) << endl;
	return 0;
}
