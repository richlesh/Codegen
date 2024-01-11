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
		MONDAY,TUESDAY,WEDNESDAY,THURSDAY,FRIDAY,SATURDAY,SUNDAY
	}
	public static void main(String[] args) {
		System.out.println(ColorRedGreenBlue.GREEN_BLUE);
		System.out.println(ColorRedGreenBlue.GREEN_BLUE);
		System.out.println(ColorRedGreenBlue.GREEN_BLUE.value());
		System.out.println(ColorRedGreenBlue.BLUE);
		System.out.println(ColorRedGreenBlue.BLUE);
		System.out.println(ColorRedGreenBlue.BLUE.value());
		System.out.println(DaysOfWeek.TUESDAY);
		System.out.println(DaysOfWeek.THURSDAY);
	}
}
