import java.util.HashMap;
import java.util.Map;
import org.pureprogrammer.Utils;

public class MapDeclTest {
	static final Map<String, Integer> sa = new HashMap<>();
	static final Map<String, Integer> sb = new HashMap<>();
	static final Map<String, Integer> sc = new HashMap<>();
	static final Map<String, Integer> sd = new HashMap<>();
	static final Map<String, Integer> se = new HashMap<>();

	static class Class1 {
		private Map<String, Integer> a = new HashMap<>();
		private Map<String, Integer> b = new HashMap<>();
		private Map<String, Integer> c = new HashMap<>();
		private Map<String, Integer> d = new HashMap<>();
		private Map<String, Integer> e = new HashMap<>();
		public Class1() {
			a = Utils.map(new Object[][] {
				{"a", 1},
				{"b", 2},
				{"c", 3}});
			b = Utils.map(new Object[][] {
				{"d", 1},
				{"e", 2},
				{"f", 3}});
			c = Utils.map(new Object[][] {
				{"g", 1},
				{"h", 5},
				{"i", 9}});
			d = new HashMap<String, Integer>();
			e = new HashMap<String, Integer>();
		}
	}
	public static void main(String[] args) {
		Map<String, Integer> ma = new HashMap<>();
		ma.put("red", 1);
		ma.put("blue", 2);
		Map<String, Integer> mb = new HashMap<>(ma);
		mb.put("yellow", 3);
		final Map<String, Integer> mc = Utils.map(new Object[][] {
			{"g", 1},
			{"h", 2},
			{"i", 3}
		});
		final Map<String, Integer> md = Utils.map(new Object[][] {
			{"j", 1},
			{"k", 5},
			{"l", 9}
		});
		System.out.println(Utils.mapToString(ma));
		System.out.println(Utils.mapToString(mb));
		System.out.println(Utils.mapToString(mc));
		System.out.println(Utils.mapToString(md));
		System.out.println(mb.get("blue"));
		System.out.println((mb.containsKey("green") ? "TRUE" : "FALSE"));
	}
}
