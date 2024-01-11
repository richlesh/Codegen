#include <iostream>
#include <map>
#include <string>

using namespace std;

enum class ColorRedGreenBlue {
	RED_GREEN,
	GREEN_BLUE,
	BLUE_GREEN,
	RED = 10,
	GREEN,
	BLUE
};
string to_string(ColorRedGreenBlue e ) {
	static const map<int, string> m = {
		{0, "RED_GREEN"},
		{1, "GREEN_BLUE"},
		{2, "BLUE_GREEN"},
		{10, "RED"},
		{11, "GREEN"},
		{12, "BLUE"}
	};
	return m.at(static_cast<int>(e));
}
ostream &operator<<(ostream& os, ColorRedGreenBlue e ) {
	return os << to_string(e);
}
enum class DaysOfWeek {
	MONDAY,
	TUESDAY,
	WEDNESDAY,
	THURSDAY,
	FRIDAY,
	SATURDAY,
	SUNDAY
};
string to_string(DaysOfWeek e ) {
	static const map<int, string> m = {
		{0, "MONDAY"},
		{1, "TUESDAY"},
		{2, "WEDNESDAY"},
		{3, "THURSDAY"},
		{4, "FRIDAY"},
		{5, "SATURDAY"},
		{6, "SUNDAY"}
	};
	return m.at(static_cast<int>(e));
}
ostream &operator<<(ostream& os, DaysOfWeek e ) {
	return os << to_string(e);
}
int main(int argc, char **argv) {
	cout << ColorRedGreenBlue::GREEN_BLUE << endl;
	cout << to_string(ColorRedGreenBlue::GREEN_BLUE) << endl;
	cout << static_cast<int>(ColorRedGreenBlue::GREEN_BLUE) << endl;
	cout << ColorRedGreenBlue::BLUE << endl;
	cout << to_string(ColorRedGreenBlue::BLUE) << endl;
	cout << static_cast<int>(ColorRedGreenBlue::BLUE) << endl;
	cout << DaysOfWeek::TUESDAY << endl;
	cout << to_string(DaysOfWeek::THURSDAY) << endl;
	return 0;
}
