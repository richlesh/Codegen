/******************************************************************************
 * This program tests classes.
 * 
 * Copyright © 2021 Richard Lesh.  All rights reserved.
 *****************************************************************************/

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.pureprogrammer.Tuple;
import org.pureprogrammer.Utils;

public class Example4 {

	static class Temperature {
/******************************************************************************
 * Internal representation for Temperature is in Celsius
 *****************************************************************************/
		private double temperatureInCelsius = 0.0;
		private static final double CELSIUS_TO_KELVIN = 273.15;
		private static final double FAHRENHEIT_TO_RANKINE = 459.67;

		public static final double KELVIN_TO_RANKINE = 1.8;

		public static double ratioROverK() {
			return KELVIN_TO_RANKINE;
		}

// Constructor
		public Temperature(double tempInCelsius) {
			temperatureInCelsius = tempInCelsius;
		}

// Celsius getter
		public double getCelsius() {
			return temperatureInCelsius;
		}

// Celsius setter
		public void setCelsius(double temperatureInCelsius) {
			this.temperatureInCelsius = temperatureInCelsius;
		}

// Kelvin getter
		public double getKelvin() {
			return getCelsius() + CELSIUS_TO_KELVIN;
		}

// Kelvin setter
		public void setKelvin(double k) {
			setCelsius(k - Temperature.CELSIUS_TO_KELVIN);
		}

// Rankine getter
		public double getRankine() {
			return getKelvin() * KELVIN_TO_RANKINE;
		}

// Rankine setter
		public void setRankine(double r) {
			setKelvin(r / ratioROverK());
		}

// Fahrenheit getter
		public double getFahrenheit() {
			return this.getRankine() - FAHRENHEIT_TO_RANKINE;
		}

// Fahrenheit setter
		public void setFahrenheit(double f) {
			setRankine(f + FAHRENHEIT_TO_RANKINE);
		}

		private int privateInt = 1;
		private static int privateStaticInt = 2;
		private static final int privateStaticFinalInt = 4;
		protected int protectedInt = 1;
		protected static int protectedStaticInt = 2;
		protected static final int protectedStaticFinalInt = 4;
		public int publicInt = 1;
		public static int publicStaticInt = 2;
		public static final int publicStaticFinalInt = 4;
	}

	static class Stack {
		private List<Integer> stack = new ArrayList<>();
		private static List<Integer> classStack = new ArrayList<>();

		public Stack() {
			stack = new ArrayList<>();
		}

		public void push(int i) {
			stack.add(i);
			classStack.add(i);
		}

		public int pop() {
			classStack.remove(classStack.size() - 1);
			return stack.remove(stack.size() - 1);
		}

		public int size() {
			return stack.size();
		}

		public static int classSize() {
			return classStack.size();
		}

		public void setStack(int i, int v) {
			if ((stack.size() > i)) {
				stack.set(i, v);
			}
		}

		public int getStack(int i) {
			if ((stack.size() > i)) {
				return stack.get(i);
			} else {
				return 0;
			}
		}
	}

	static class Dictionary {
		private Map<String, String> dictionary = new HashMap<>();
		private static Map<String, String> publicDictionary = new HashMap<>();

		public Dictionary() {
			dictionary = new HashMap<>();
		}

		public void add(String name, String phone) {
			dictionary.put(name, phone);
		}

		public String find(String name) {
			return dictionary.get(name);
		}
	}

	enum Rank {
		Private, Captain, General
	}

	static class NameAndRank {
		private Tuple.T2<String, Rank> data;
		private static Tuple.T2<String, Rank> staticData;
		private Rank rank;
		private Dictionary dict;

		public NameAndRank(String name, final Rank rank) {
			data = Tuple.makeTuple(name, rank);
			staticData = data;
			this.rank = rank;
			dict = new Dictionary();
			dict.add(name, "555-5555");
		}

		public Tuple.T2<String, Rank> get() {
			return data;
		}

		public Rank getRank() {
			return rank;
		}

		public String toString() {
			String result = "";
			switch (data.second()) {
				case Private:
					result = "Private ";
					break;
				case Captain:
					result = "Captain ";
					break;
				case General:
					result = "General ";
					break;
			}
			return result + data.first();
		}
	}

	enum Color {
		red, green, blue
	}

	static String passColorFunction(final Color c) {
		String result = "";
		switch (c) {
			case red:
				result = "red";
				break;
			case green:
				result = "green";
				break;
			case blue:
				result = "blue";
				break;
		}
		return result;
	}

	static Color returnColorFunction(int i) {
		Color result;
		switch (i) {
			case 10:
				result = Color.green;
				break;
			case 20:
				result = Color.blue;
				break;
			default:
				result = Color.red;
				break;
		}
		return result;
	}

	public static void main(String[] args) {
		Temperature t = new Temperature(0.);

		t.setFahrenheit(-40.);
		System.out.println(Utils.format("Celcius: {0:.2f}", t.getCelsius()));
		System.out.println(Utils.format("Kelvin: {0:.2f}", t.getKelvin()));
		System.out.println(Utils.format("Fahrenheit: {0:.2f}", t.getFahrenheit()));
		System.out.println(Utils.format("Rankine: {0:.2f}", t.getRankine()));
		System.out.println(Utils.format("KELVIN_TO_RANKINE: {0:.2f}", Temperature.KELVIN_TO_RANKINE));
		System.out.println(Utils.format("Rankine/Kelvin: {0:.2f}", Temperature.ratioROverK()));
		System.out.println();

		Stack stack = new Stack();
		stack.push(1);
		stack.push(2);
		stack.push(3);
		System.out.println(String.valueOf(stack.pop()));
		System.out.println(String.valueOf(stack.pop()));
		System.out.println(String.valueOf(stack.pop()));

		Dictionary dict = new Dictionary();
		dict.add("Rich", "555-5555");
		System.out.println(dict.find("Rich"));

		NameAndRank nar = new NameAndRank("Rich", Rank.General);
		Tuple.T2<String, Rank> narTuple = nar.get();
		System.out.println(nar.toString());

		Color c = Color.red;
		if (c == Color.red) {
			System.out.println("RED");
		}

		c = Color.blue;
		if (c == Color.red) {
			System.out.println("RED");
		} else if (c == Color.green) {
			System.out.println("GREEN");
		} else if (c == Color.blue) {
			System.out.println("BLUE");
		}

		System.out.println(passColorFunction(c));
		System.out.println(passColorFunction(Color.green));
		System.out.println(returnColorFunction(10));
		System.out.println(returnColorFunction(5));
	}
}

