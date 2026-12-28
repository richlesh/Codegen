/******************************************************************************
 * This program tests classes.
 * 
 * Copyright © 2021 Richard Lesh.  All rights reserved.
 *****************************************************************************/

#undef NDEBUG

#include "Utils.hpp"
#include <fmt/format.h>
#include <iostream>
#include <map>
#include <memory>
#include <string>
#include <tuple>
#include <unordered_map>
#include <vector>

using namespace Utils;
using namespace std;

class Temperature {
private:
/******************************************************************************
 * Internal representation for Temperature is in Celsius
 *****************************************************************************/
	double temperature_in_celsius;
	static constexpr double CELSIUS_TO_KELVIN = 273.15;
	static constexpr double FAHRENHEIT_TO_RANKINE = 459.67;

private:
	int private_int;
	static int PRIVATE_STATIC_INT;
	static constexpr int PRIVATE_STATIC_FINAL_INT = 4;
protected:
	int protected_int;
	static int PROTECTED_STATIC_INT;
	static int const PROTECTED_STATIC_FINAL_INT;
public:
	int public_int;
	static int PUBLIC_STATIC_INT;
	static int const PUBLIC_STATIC_FINAL_INT;

public:
	static double const KELVIN_TO_RANKINE;

	static double ratio_rankine_over_kelvin() noexcept {
		return Temperature::KELVIN_TO_RANKINE;
	}

// Constructor
	Temperature(double temp_in_celsius) noexcept {
		this->temperature_in_celsius = temp_in_celsius;
		private_int = 5;
		protected_int = 6;
		public_int = 7;
	}

// Celsius getter
	double get_celsius() noexcept {
		return this->temperature_in_celsius;
	}

// Celsius setter
	void set_celsius(double temperature_in_celsius) noexcept {
		this->temperature_in_celsius = temperature_in_celsius;
	}

// Kelvin getter
	double get_kelvin() noexcept {
		return get_celsius() + CELSIUS_TO_KELVIN;
	}

// Kelvin setter
	void set_kelvin(double k) noexcept {
		set_celsius(k - Temperature::CELSIUS_TO_KELVIN);
	}

// Rankine getter
	double get_rankine() noexcept {
		return this->get_kelvin() * Temperature::KELVIN_TO_RANKINE;
	}

// Rankine setter
	void set_rankine(double r) noexcept {
		set_kelvin(r / ratio_rankine_over_kelvin());
	}

// Fahrenheit getter
	double get_fahrenheit() noexcept {
		return this->get_rankine() - FAHRENHEIT_TO_RANKINE;
	}

// Fahrenheit setter
	void set_fahrenheit(double f) noexcept {
		set_rankine(f + Temperature::FAHRENHEIT_TO_RANKINE);
	}

};
int Temperature::PRIVATE_STATIC_INT = 2;
int Temperature::PROTECTED_STATIC_INT = 2;
const int Temperature::PROTECTED_STATIC_FINAL_INT = 4;
int Temperature::PUBLIC_STATIC_INT = 2;
const int Temperature::PUBLIC_STATIC_FINAL_INT = 4;
const double Temperature::KELVIN_TO_RANKINE = 1.8;

class Stack {
private:
	vector<int> stack = {};
	static const vector<int> CLASS_STACK;

public:
	Stack() noexcept {
		stack = {};
	}

	void push(int i) noexcept {
		Utils::push(stack, i);
	}

	int pop() noexcept {
		return Utils::pop(stack);
	}

	int peek() noexcept {
		return Utils::peek(stack);
	}

	unsigned int size() noexcept {
		return stack.size();
	}

	static unsigned int class_size() noexcept {
		return CLASS_STACK.size();
	}

	void set_stack(unsigned int i, int v) noexcept {
		if (stack.size() > i) {
			stack[i] = v;
		}
	}

	int get_stack(unsigned int i) noexcept {
		if (stack.size() > i) {
			return stack[i];
		} else {
			return 0;
		}
	}
};
const vector<int> Stack::CLASS_STACK = {};

class Dictionary {
private:
	unordered_map<string, string> dictionary = {};
	static const unordered_map<string, string> PUBLIC_DICTIONARY;

public:
	Dictionary() noexcept {
		dictionary = {};
	}

	void add(string name, string phone) noexcept {
		dictionary[name] = phone;
	}

	string find(string name) noexcept {
		return dictionary.at(name);
	}
};
const unordered_map<string, string> Dictionary::PUBLIC_DICTIONARY = {};

enum class Rank {
	PRIVATE,
	CAPTAIN,
	GENERAL
};
string to_string(Rank e ) {
	static const map<int, string> m = {
		{0, "PRIVATE"},
		{1, "CAPTAIN"},
		{2, "GENERAL"}
	};
	return m.at(static_cast<int>(e));
}
ostream &operator<<(ostream& os, Rank e ) {
	return os << to_string(e);
}

class NameAndRank {
private:
	tuple<string, Rank> data;
	static const tuple<string, Rank> STATIC_DATA;
	Rank rank;
	shared_ptr<Dictionary> dict;

public:
	NameAndRank(string name, Rank const rank) noexcept {
		shared_ptr<Dictionary> d(new Dictionary());
		d->add(name, "555-5555");
		data = make_tuple(name, rank);
		this->rank = rank;
		dict = d;
	}

	tuple<string, Rank> get() noexcept {
		return data;
	}

	Rank get_rank() noexcept {
		return rank;
	}

	string to_string() noexcept {
		string result = "";
		switch (std::get<1>(data)) {
			case Rank::PRIVATE:
				result = "Private ";
				break;
			case Rank::CAPTAIN:
				result = "Captain ";
				break;
			case Rank::GENERAL:
				result = "General ";
				break;
		}
		return result + std::get<0>(data);
	}
};
const tuple<string, Rank> NameAndRank::STATIC_DATA = make_tuple("Bubba", Rank::GENERAL);

enum class Color {
	RED,
	GREEN,
	BLUE
};
string to_string(Color e ) {
	static const map<int, string> m = {
		{0, "RED"},
		{1, "GREEN"},
		{2, "BLUE"}
	};
	return m.at(static_cast<int>(e));
}
ostream &operator<<(ostream& os, Color e ) {
	return os << to_string(e);
}

string pass_color_function(Color const c) noexcept {
	string result = "";
	switch (c) {
		case Color::RED:
			result = "red";
			break;
		case Color::GREEN:
			result = "green";
			break;
		case Color::BLUE:
			result = "blue";
			break;
	}
	return result;
}

Color return_color_function(int i) noexcept {
	Color result;
	switch (i) {
		case 10:
			result = Color::GREEN;
			break;
		case 20:
			result = Color::BLUE;
			break;
		default:
			result = Color::RED;
			break;
	}
	return result;
}

int main(int argc, char **argv) {
	shared_ptr<Temperature> t(new Temperature(0.0));

	t->set_fahrenheit(-40.0);
	cout << fmt::format("Celcius: {0}", t->get_celsius()) << endl;
	cout << fmt::format("Kelvin: {0}", t->get_kelvin()) << endl;
	cout << fmt::format("Fahrenheit: {0}", t->get_fahrenheit()) << endl;
	cout << fmt::format("Rankine: {0}", t->get_rankine()) << endl;
	cout << fmt::format("KELVIN_TO_RANKINE: {0}", Temperature::KELVIN_TO_RANKINE) << endl;
	cout << fmt::format("Rankine/Kelvin: {0}", Temperature::ratio_rankine_over_kelvin()) << endl;
	cout << endl;

	shared_ptr<Stack> stack(new Stack());
	stack->push(1);
	stack->push(2);
	stack->push(3);
	cout << stack->pop() << endl;
	cout << stack->pop() << endl;
	cout << stack->pop() << endl;

	shared_ptr<Dictionary> dict(new Dictionary());
	dict->add("Rich", "555-5555");
	cout << dict->find("Rich") << endl;

	shared_ptr<NameAndRank> nar(new NameAndRank("Rich", Rank::GENERAL));
	tuple<string, Rank> nar_tuple = nar->get();
	cout << nar->to_string() << endl;

	Color c = Color::RED;
	if (c == Color::RED) {
		cout << "RED" << endl;
	}

	c = Color::BLUE;
	if (c == Color::RED) {
		cout << "RED" << endl;
	} else if (c == Color::GREEN) {
		cout << "GREEN" << endl;
	} else if (c == Color::BLUE) {
		cout << "BLUE" << endl;
	}

	cout << pass_color_function(c) << endl;
	cout << pass_color_function(Color::GREEN) << endl;
	cout << to_string(return_color_function(10)) << endl;
	cout << to_string(return_color_function(5)) << endl;
	return 0;
}

