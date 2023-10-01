<<<<<<<<<<<<<<<<<<<< File
public class File {

}
<<<<<<<<<<<<<<<<<<<< Comments
public class Comments {
// This is a comment
/******************************************************************************
 * This is a
 * multi-line
 * comment
 *****************************************************************************/
}
<<<<<<<<<<<<<<<<<<<< ScalarDecl
public class ScalarDecl {
	static int i = 32, j = -64, k;
	static class Class1 {
		public static final String s, t = "hello", u = "bye";
	}
	public static void main(String[] args) {
		double f = 32.0, g, h = -128.0;
	}
}
<<<<<<<<<<<<<<<<<<<< ListDecl
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.pureprogrammer.Utils;

public class ListDecl {
	static List<Integer> a = new ArrayList<>(Collections.nCopies(32, null));
	static List<Integer> b = a;
	static List<Integer> c = Utils.listFromIntegers(new int[]{1, 2, 3, 4});
	static List<Integer> d = Utils.listFromIntegers(new int[]{1, 5, 9});
	static List<Integer> e = new ArrayList<>();

	static class Class1 {
		 List<Integer> a = new Array[32];
		 List<Integer> b = a;
		 List<Integer> c = Utils.listFromIntegers(new int[]{1, 2, 3, 4});
		 List<Integer> d = Utils.listFromIntegers(new int[]{1, 5, 9});
		 List<Integer> e = new ArrayList<>();
	}
	public static void main(String[] args) {
		List<Integer> a = new ArrayList<>(Collections.nCopies(32, null));
		List<Integer> b = a;
		List<Integer> c = Utils.listFromIntegers(new int[]{1, 2, 3, 4});
		List<Integer> d = Utils.listFromIntegers(new int[]{1, 5, 9});
		List<Integer> e = new ArrayList<>();
	}
}
<<<<<<<<<<<<<<<<<<<< MapDecl
import java.util.HashMap;
import java.util.Map;
import org.pureprogrammer.Utils;

public class MapDecl {
	static Map<String, Integer> a = new HashMap<>();
	static Map<String, Integer> b = a;
	static Map<String, Integer> c = Utils.map(new Object[][] {
		{"a", 1},
		{"b", 2},
		{"c", 3}
	});
	static Map<String, Integer> d = Utils.map(new Object[][] {
		{"a", 1},
		{"b", 5},
		{"c", 9}
	});

	static class Class1 {
		private Map<String, Integer> a = new HashMap<>();
		private Map<String, Integer> b = a;
		private Map<String, Integer> c = Utils.map(new Object[][] {
			{"a", 1},
			{"b", 2},
			{"c", 3}
		});
		private Map<String, Integer> d = Utils.map(new Object[][] {
			{"a", 1},
			{"b", 5},
			{"c", 9}
		});
	}
	public static void main(String[] args) {
		Map<String, Integer> a = new HashMap<>();
		Map<String, Integer> b = a;
		Map<String, Integer> c = Utils.map(new Object[][] {
			{"a", 1},
			{"b", 2},
			{"c", 3}
		});
		Map<String, Integer> d = Utils.map(new Object[][] {
			{"a", 1},
			{"b", 5},
			{"c", 9}
		});
	}
}
<<<<<<<<<<<<<<<<<<<< TupleDecl
import org.pureprogrammer.Tuple;

public class TupleDecl {
	static Tuple.T3<Integer, Double, String> c = Tuple.makeTuple(1, 3.1415, "hello");
	static Tuple.T3<Integer, Double, String> d = Tuple.makeTuple(1, 3.1415, "hello");

	static class Class1 {
		 Tuple.T3<Integer, Double, String> c = Tuple.makeTuple(1, 3.1415, "hello");
		 Tuple.T3<Integer, Double, String> d = Tuple.makeTuple(1, 3.1415, "hello");
	}
	public static void main(String[] args) {
		Tuple.T3<Integer, Double, String> c = Tuple.makeTuple(1, 3.1415, "hello");
		Tuple.T3<Integer, Double, String> d = Tuple.makeTuple(1, 3.1415, "hello");
		int a;
		double b;
		String s;
		a = c.first();
		b = c.second();
		s = c.third();
	}
}
<<<<<<<<<<<<<<<<<<<< ClassDecl
import java.util.HashMap;
import java.util.Map;

public class ClassDecl {
	static class Class1 {
		enum Color {
			RED, GREEN, BLUE
		}
// comment 1
		protected String s;
/******************************************************************************
 * 		line 1
 * 		line 2
 * 		line 3
 *****************************************************************************/
		private int i = 326;
		private Class1(int x, String s) {
			i = x;
			this.s = s;
		}
		private int getInt() {
			return i;
		}
		private String getString() {
			return s;
		}
	}
	public static void main(String[] args) {
		Class1 o = new Class1(3, "Hello");
		int a = o.getInt();
		String s = o.getString();
	}
}
<<<<<<<<<<<<<<<<<<<< FuncDecl
public class FuncDecl {
	static int Func1(int a, boolean b) {
		return b ? a : 0;
	}
	public static void main(String[] args) {
		int a = Func1(326, true);
		a = Func1(326, false);
	}
}
<<<<<<<<<<<<<<<<<<<< Case
import java.util.HashMap;
import java.util.Map;

public class FuncDecl {
	static final int AN_INT_CONST = 3;
	static int func1AndFunc2(int anInt, boolean aBool) {
		return aBool ? anInt : 0;
	}
	enum ColorRedGreenBlue {
		RED_GREEN, GREEN_BLUE, BLUE_GREEN
	}
	static class ClassOneTwo {
		public String aStringMember;
		private int anIntMember = 326;
		private ClassOneTwo(int xArg, String sArg) {
			anIntMember = xArg;
			this.s = sArg;
		}
		private int getInt() {
			return anIntMember;
		}
		private String getString() {
			return aStringMember;
		}
	}
	public static void main(String[] args) {
		int abcDef = func1AndFunc2(326, true);
		abcDef = func1AndFunc2(326, false);
		abcDef = AN_INT_CONST;
		ClassOneTwo anObject = new ClassOneTwo(3, "Hello");
		int anInt = anObject.getInt();
		String aString = anObject.getString();
		ColorRedGreenBlue colorRedGreenBlue = ColorRedGreenBlue.GREEN_BLUE;
	}
}
<<<<<<<<<<<<<<<<<<<< Print
public class ScalarDecl {
	static int i = 32, j = -64;
	public static void main(String[] args) {
		double f = 32.0, h = -128.0;
		String s = "Hello";
		System.out.print(i + j);
		System.out.println(f + h);
		System.out.println(s);
		System.out.print(i + s + f);
		System.out.println();
		System.out.print(s + h + j);
		System.out.println();
		i = 64;
		j = 128;
		System.out.println(i + j + "Goodbye");
		System.out.println("Goodbye" + h + f);
	}
}
<<<<<<<<<<<<<<<<<<<< If
public class ScalarDecl {
	public static void main(String[] args) {
		double f = 32.0;
		if (f < 64) {
			System.out.println("Less");
		}
		if (f < 64) {
			System.out.println("Less");
		} else {
			System.out.println("Equal or More");
		}
		if (f < 64) {
			System.out.println("Less");
		} else if (f > 64) {
			System.out.println("More");
		} else {
			System.out.println("Equal");
		}
	}
}
<<<<<<<<<<<<<<<<<<<< Eval
public class ScalarDecl {
	public static void main(String[] args) {
		System.out.println("True");
		System.out.println("2");
		System.out.println("2");
		System.out.println("!2");
		System.out.println("3");
	}
}
<<<<<<<<<<<<<<<<<<<< While
public class While {
	public static void main(String[] args) {
		int i = 10;
		while (i > 0) {
			System.out.println(i);
			--i;
		}
		do {
			System.out.println(i);
			++i;
		} while (i < 10);
	}
}
<<<<<<<<<<<<<<<<<<<< For
public class For {
	public static void main(String[] args) {
		int i = 10;
		for (i = 0; i <= 10; ++i) {
			System.out.println(i);
		}
		for (long j = 0; j < 10; j += 2) {
			System.out.println(j);
		}
		for (double d = 0.0; d < 10.0; ++d) {
			System.out.println(d);
		}
		for (i = 0; i < 10; ++i) {
			System.out.println(i);
			if (i == 5) {
				break;
			}
		}
		for (long j = 10; j > 0; --j) {
			System.out.println(j);
			if (i == 5) {
				continue;
			}
		}
	}
}
<<<<<<<<<<<<<<<<<<<< ForEach
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.pureprogrammer.Utils;

public class For {
	public static void main(String[] args) {
		int i = 10;
		List<Integer> v = Utils.listFromIntegers(new int[]{1, 2, 3, 4});
		String s = "Hello";
		for (i : v) {
			System.out.println(i);
		}
		for (int i : v) {
			System.out.println(i);
		}
		for (String c : new Utils.StringCodepointsIterable(s)) {
			System.out.println(c);
		}
	}
}
<<<<<<<<<<<<<<<<<<<< Switch
public class For {
	public static void main(String[] args) {
		int i = 10;
		String c = "A";
		String s = "Hello";
		switch (i) {
			case 1:
				++i;
				break;
			case 2:
				i += 2;
				break;
		}
		switch (c) {
			case "A":
			case "B":
			case "C":
				++i;
				break;
			case "D":
			case "E":
			case "F":
				i += 2;
				break;
			default:
				i += 3;
				break;
		}
		switch (s) {
			case "Hello":
				++i;
				break;
			case "Goodbye":
			case "Adios":
				i += 2;
				break;
			default:
				i += 3;
				break;
		}
	}
}
<<<<<<<<<<<<<<<<<<<< TryCatch
public class For {
	static int func(int i) throws Exception {
		if (i < 0) {
			throw new Exception("message");
		}
		return Math.sqrt(i);
	}
	public static void main(String[] args) {
		int i = 3;
		try {
			i = func(i);
			System.out.println(i);
		} catch (RuntimeException ex) {
			System.out.println("Runtime Exception");
		} catch (Exception ex) {
			System.out.println("Runtime Exception");
		}
	}
}
<<<<<<<<<<<<<<<<<<<< Asssertions
public class For {
	static int func(int i) {
		assert i >= 0 : "Sqrt arg must be non-negative!";
		int j;
		j = Math.sqrt(i);
		assert j >= 0 : "Sqrt result must be non-negative!";
		return j;
	}
	public static void main(String[] args) {
		int i = 3;
		assert i == 3 : "i == 3";
		i = func(i);
		assert i <= 3 : "i <= 3";
		System.out.println(i);
	}
}
<<<<<<<<<<<<<<<<<<<<
