import java.util.HashMap;
import java.util.Map;

public class EnumDeclTest {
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
	enum DaysOfWeek {
		MONDAY(0),
		TUESDAY(1),
		WEDNESDAY(2),
		THURSDAY(3),
		FRIDAY(4),
		SATURDAY(5),
		SUNDAY(6);

		private static Map<Integer, DaysOfWeek> byValue = new HashMap<>();
		static {
		    for (DaysOfWeek e: values()) {
		        byValue.put(e.value, e);
		    }
		}
		public final int value;
		private DaysOfWeek(int v) { value = v; }
		public int value() { return value; }
		public static DaysOfWeek valueOf(int i) {
		    DaysOfWeek result = byValue.get(i);
		    return result;
		}
	}
	public static void main(String[] args) {
		System.out.println(ColorRedGreenBlue.GREEN_BLUE);
		int value = ColorRedGreenBlue.GREEN_BLUE.value();
		System.out.println(value);
		System.out.println(ColorRedGreenBlue.BLUE);
		value = ColorRedGreenBlue.BLUE.value();
		System.out.println(value);
		System.out.println(DaysOfWeek.TUESDAY);
		value = DaysOfWeek.THURSDAY.value();
		System.out.println(value);
		final DaysOfWeek dow = DaysOfWeek.WEDNESDAY;
		System.out.println(dow);
		value = dow.value();
		System.out.println(value);
		final ColorRedGreenBlue color = ColorRedGreenBlue.valueOf(12);
		System.out.println(color);
		value = color.value();
		System.out.println(value);
		final DaysOfWeek dow2 = DaysOfWeek.valueOf(3);
		System.out.println(dow2);
		value = dow2.value();
		System.out.println(value);
		boolean b = dow == dow2;
		System.out.println((b ? "TRUE" : "FALSE"));
		b = dow == DaysOfWeek.WEDNESDAY;
		System.out.println((b ? "TRUE" : "FALSE"));
	}
}
