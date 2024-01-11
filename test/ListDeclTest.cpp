#include "Utils.hpp"
#include <iostream>
#include <string>
#include <vector>

using namespace Utils;
using namespace std;

vector<int> a = {1, 2, 3};
vector<int> b = a;
vector<int> c = {};
vector<int> d = {};
vector<int> e = {};

class Class1 {
private:
	vector<int> a = {};
	vector<int> b = {};
	vector<int> c = {};
	vector<int> d = {};
	vector<int> e = {};
public:
	Class1() noexcept {
		a = vector<int>{};
		b = a;
		c = vector<int>{1, 2, 3, 4};
		d = vector<int>{1, 5, 9};
		e = vector<int>{};
	}
};
int main(int argc, char **argv) {
	const vector<int> ma(32);
	const vector<int> mb = ma;
	const vector<int> mc = {1, 2, 3, 4};
	const vector<int> md = {1, 5, 9};
	const vector<int> me = {};
	cout << to_string(ma) << endl;
	cout << mb << endl;
	cout << mc << endl;
	cout << md << endl;
	cout << me << endl;
	return 0;
}
