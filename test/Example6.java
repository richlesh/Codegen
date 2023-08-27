/******************************************************************************
 * This program demonstrates regular expressions.
 * 
 * Copyright © 2020 Richard Lesh.  All rights reserved.
 *****************************************************************************/

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import org.pureprogrammer.Utils;

public class Example6 {

	public static void main(String[] args) {
		String s = "Four score and seven years ago...";
		Pattern reggie = Pattern.compile("S.*E", Pattern.CASE_INSENSITIVE);
		System.out.println("Match 1: " + String.valueOf(reggie.matcher(s).find()));
		System.out.println("Match 2: " + String.valueOf(Pattern.compile("\\bs.*e\\b").matcher(s).find()));
		System.out.println("Match 3: " + String.valueOf(Pattern.compile("S...E", Pattern.CASE_INSENSITIVE).matcher(s).find()));
		System.out.println("Match 4: " + String.valueOf(Pattern.compile("b.d").matcher(s).find()));

		List<String> subgroups = new ArrayList<>();
		reggie = Pattern.compile("(\\w+)\\s*(\\w+)");
		subgroups = Utils.findFirst(reggie, s);
		System.out.println("Find First (with subgroups): " + Utils.listToString(subgroups));
		subgroups = Utils.findFirst(Pattern.compile("(\\w+)\\s*(\\w+)"), s);
		System.out.println("Find First (with subgroups): " + Utils.listToString(subgroups));

		List<String> matches = new ArrayList<>();
		reggie = Pattern.compile("[ABC]", Pattern.CASE_INSENSITIVE);
		matches = Utils.findAll(reggie, s);
		System.out.println("Find All: (matches only)" + Utils.listToString(matches));
		matches = Utils.findAll(Pattern.compile("\\w+"), s);
		System.out.println("Find All: (matches only)" + Utils.listToString(matches));

		reggie = Pattern.compile("\\.");
		System.out.println("Replace First 1: " + reggie.matcher(s).replaceFirst("!"));
		System.out.println("Replace First 2: " + Pattern.compile("\\b...\\b").matcher(s).replaceFirst("???"));
		System.out.println("Replace First 3: " + Pattern.compile("A.O", Pattern.CASE_INSENSITIVE).matcher(s).replaceFirst("???"));
		System.out.println("Replace First 4: " + Pattern.compile("(\\w+) (\\w+)").matcher(s).replaceFirst("$2 $1"));

		reggie = Pattern.compile("\\.");
		System.out.println("Replace All 1: " + reggie.matcher(s).replaceAll("?"));
		System.out.println("Replace All 2: " + Pattern.compile("(\\w+) (\\w+)").matcher(s).replaceAll("$2 $1"));

		reggie = Pattern.compile(" ");
		System.out.println("Split 1: " + Utils.listToString(Arrays.asList(reggie.split(s))));
		System.out.println("Split 2: " + Utils.listToString(Arrays.asList(Pattern.compile("[eo]").split(s))));
		System.out.println("Split 3: " + Utils.listToString(Arrays.asList(Pattern.compile("\\s").split(s))));
		System.out.println("Split 4: " + Utils.listToString(Arrays.asList(Pattern.compile("\\W+").split(s))));
	}
}

