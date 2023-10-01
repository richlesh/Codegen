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
		 static String s, t = "hello", u = "bye";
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
<<<<<<<<<<<<<<<<<<<<
