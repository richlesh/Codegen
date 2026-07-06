import java.util.HashMap;
import java.util.Map;
import org.pureprogrammer.Utils;

public class ClassDeclTest {
	static final int AN_INT_CONST = 3;
	static int func1AndFunc2(int anInt, boolean aBool) {
		return aBool ? anInt : 0;
	}
	enum ColorRedGreenBlue {
		RED_GREEN(0),
		GREEN_BLUE(1),
		BLUE_GREEN(2),
		RED(10),
		GREEN(11),
		BLUE(12);

		private static Map<Integer, ColorRedGreenBlue> byValue = new HashMap<>();
		static {
		    for (ColorRedGreenBlue e: values()) {
		        byValue.put(e.value, e);
		    }
		}
		public final int value;
		private ColorRedGreenBlue(int v) { value = v; }
		public int value() { return value; }
		public static ColorRedGreenBlue valueOf(int i) {
		    ColorRedGreenBlue result = byValue.get(i);
		    return result;
		}
	}
	static class ClassOneTwo {
		public String aStringMember;
		private int anIntMember;
		private static final int aClassMember = 326;
		public ClassOneTwo(int xArg, String sArg) {
			anIntMember = xArg;
			this.aStringMember = sArg;
		}
		public int getInt() {
			return anIntMember;
		}
		public String getString() {
			return aStringMember;
		}
	}
	public static void main(String[] args) {
		int abcDef = func1AndFunc2(326, true);
		System.out.println(abcDef);
		abcDef = func1AndFunc2(326, false);
		System.out.println(abcDef);
		abcDef = AN_INT_CONST;
		System.out.println(abcDef);
		final ClassOneTwo anObject = new ClassOneTwo(3, "Hello");
		final int anInt = anObject.getInt();
		final String aString = anObject.getString();
		final ColorRedGreenBlue colorRedGreenBlue = ColorRedGreenBlue.GREEN_BLUE;
		System.out.println(abcDef);
		System.out.println(anInt);
		System.out.println(aString);
		System.out.println(colorRedGreenBlue);
		System.out.println(ColorRedGreenBlue.BLUE.value());
	}
}
