package org.pureprogrammer;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Utils {
    public static void debug(boolean b, String msg) {
        StackTraceElement ste = Thread.currentThread().getStackTrace()[2];
        String filename = ste.getFileName();
        if (filename.endsWith(".java")) 
            filename = filename.substring(0, filename.length() - 5);
        if (b) System.out.println("debug: " + filename + "(" + ste.getLineNumber() + ") " + msg);
    }
    
    public static void debug(String msg) {
        StackTraceElement ste = Thread.currentThread().getStackTrace()[2];
        String filename = ste.getFileName();
        if (filename.endsWith(".java")) 
            filename = filename.substring(0, filename.length() - 5);
        System.out.println("debug: " + filename + "(" + ste.getLineNumber() + ") " + msg);
    }

    public static int ipow(int base, int exp) {
        assert exp >= 0: "ipow() exponent must be >=0 but was " + exp;
        int result = 1;
        int pow = base;
        while (exp != 0) {
            if ((exp & 1) == 1) {
                result *= pow;
            }
            exp >>= 1;
            pow *= pow;
        }
        return result;
    }

    public static long lpow(long base, long exp) {
        assert exp >= 0: "lpow() exponent must be >=0 but was " + exp;
        long result = 1;
        long pow = base;
        while (exp != 0) {
            if ((exp & 1) == 1) {
                result *= pow;
            }
            exp >>= 1;
            pow *= pow;
        }
        return result;
    }

    public static String elementFormatter(Object o) {
        if (o == null) {
            return "null";
        } else if (o instanceof String) {
            return "\"" + o + "\"";
        } else if (o instanceof List) {
            return Utils.listToString((List<?>)o);
        } else if (o instanceof Map) {
            return Utils.mapToString((Map<?,?>)o);
        } else {
            return o.toString();
        }
    }

    public static String join(String delim, Object... args) {
        String[] s_args = new String[args.length];
        for (int i = 0; i < args.length; ++i) {
            s_args[i] = args[i].toString();
        }
        return String.join(delim, s_args);
    }

    public static <T> String listToString(List<T> list) {
        List<String> strList = new ArrayList<String>();
        for (Object o : list) {
            strList.add(elementFormatter(o));
        }
        return "[" + String.join(", ", strList) + "]";
    }

    public static <K, V> String mapToString(Map<K, V> map) {
        StringBuilder result = new StringBuilder();
        for (Object key : map instanceof SortedMap ? map.keySet() : map.keySet().stream().sorted().collect(Collectors.toList())) {
            if (result.length() != 0)
                result.append(", ");
            result.append(elementFormatter(key) + " => " + elementFormatter(map.get(key)));
        }
        return "{" + result + "}";
    }

    @SuppressWarnings("unchecked")
    public static <K, V> Map<K, V> map(Object[][] values) {
        return Stream.of(values).collect(Collectors.toMap(data -> (K) data[0], data -> (V) data[1]));
    }

    
    public static String tupleToString(Tuple tuple) {
        return tuple.toString();
    }

    public static boolean defined(Object o) {
        return o != null;
    }
    public static boolean isDefined(Object o) {
        return o != null;
    }

    public static boolean isEmpty(String s) {
        return !defined(s) || s.length() == 0;
    }
    
    public static boolean isBlank(String s) {
        return !defined(s) || trim(s).length() == 0;
    }
    
    public static String ltrim(String s) {
        int i = 0;
        while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
            ++i;
        }
        return s.substring(i);
    }

    public static String rtrim(String s) {
        int i = s.length() - 1;
        while (i >= 0 && Character.isWhitespace(s.charAt(i))) {
            --i;
        }
        return s.substring(0, i+1);
    }

    public static String trim(String s) {
        return ltrim(rtrim(s));
    }
    
    public static List<Boolean> listFromBooleans(boolean... args)
    {
        ArrayList<Boolean> array = new ArrayList<>(args.length);
        for (int i = 0; i < args.length; ++i) {
            array.add(args[i]);
        }
        return array;
    }
    
    public static List<Byte> listFromBytes(byte... args)
    {
        ArrayList<Byte> array = new ArrayList<>(args.length);
        for (int i = 0; i < args.length; ++i) {
            array.add(args[i]);
        }
        return array;
    }
    
    public static List<Short> listFromShorts(short... args)
    {
        ArrayList<Short> array = new ArrayList<>(args.length);
        for (int i = 0; i < args.length; ++i) {
            array.add(args[i]);
        }
        return array;
    }
    
    public static List<Integer> listFromIntegers(int... args)
    {
        ArrayList<Integer> array = new ArrayList<>(args.length);
        for (int i = 0; i < args.length; ++i) {
            array.add(args[i]);
        }
        return array;
    }
    
    public static List<Long> listFromLongs(long... args)
    {
        ArrayList<Long> array = new ArrayList<>(args.length);
        for (int i = 0; i < args.length; ++i) {
            array.add(args[i]);
        }
        return array;
    }
    
    public static List<Double> listFromDoubles(double... args)
    {
        ArrayList<Double> array = new ArrayList<>(args.length);
        for (int i = 0; i < args.length; ++i) {
            array.add(args[i]);
        }
        return array;
    }
    
    public static List<String> listFromStrings(String... args)
    {
        ArrayList<String> array = new ArrayList<>(args.length);
        for (int i = 0; i < args.length; ++i) {
            array.add(args[i]);
        }
        return array;
    }
    
    public static int getbyte(InputStream is)
    {
        int i;
        try {
            i = is.read();
        } catch (IOException ex) {
            i = -1;
        }
        return i;
    }

    public static int getbytes(InputStream is, byte[] b)
    {
        int i;
        try {
            i = is.read(b);
        } catch (IOException ex) {
            i = -1;
        }
        return i;
    }

    private static BufferedReader cin_reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
//    private static BufferedReader char_reader = new BufferedReader(System.console().reader());
    // Returns char or -1 on EOF or error
    public static int getchar() {
        return getchar(cin_reader);
    }

    public static int getchar(BufferedReader reader) {
        try {
            int c;
            if ((c = reader.read()) != -1) {
                if (Character.isHighSurrogate((char)c)) {
                    int c2;
                    if ((c2 = reader.read()) != -1) {
                        if (Character.isLowSurrogate((char)c2)) {
                            return Character.toCodePoint((char)c, (char)c2);
                        }
                    }
                } else {
                    return c;
                }
            }
        } catch (IOException ex) {
            // nop
        }
        return -1;
    }

    public static String getline() {
        return getline(cin_reader);
    }

    public static String getline(BufferedReader reader) {
        try {
            return reader.readLine();
        } catch (IOException ex) {
            return null;
        }
    }

    public static long filesize(String filepath) {
        File file = new File(filepath);
        if (file.exists()) {
            return file.length();
        } else {
            return -1;
        }
    }

    public static int cpLength(String s) {
        return (int)s.codePoints().count();
    }

    public static int cpAt(String s, int pos) {
        int i = 0;
        PrimitiveIterator.OfInt iter = s.codePoints().iterator();
        while (iter.hasNext()) {
            int cp = iter.nextInt();
            if (i == pos) return cp;
            ++i;
        }
        return -1;
    }

    public static String uniAt(String s, int pos) {
        int cp = cpAt(s, pos);
        return cp == -1 ? "" : new String(Character.toChars(cp));
    }

    public static String cpSubstring(String s, int pos) {
        int i = 0;
        StringBuilder sb = new StringBuilder();
        PrimitiveIterator.OfInt iter = s.codePoints().iterator();
        while (iter.hasNext()) {
            int cp = iter.nextInt();
            if (i >= pos) {
                sb.append(Character.toChars(cp));
            }
            ++i;
        }
        return sb.toString();
    }

    public static String cpSubstring(String s, int pos, int endPos) {
        int length = endPos - pos;
        int i = 0;
        StringBuilder sb = new StringBuilder();
        PrimitiveIterator.OfInt iter = s.codePoints().iterator();
        while (iter.hasNext()) {
            int cp = iter.nextInt();
            if (i >= pos) {
                if (length <= 0) break;
                sb.append(Character.toChars(cp));
                --length;
            }
            ++i;
        }
        return sb.toString();
    }

    public static int cpIndexOf(String s, int search) {
        return cpIndexOf(s, search, 0);
    }

    public static int cpIndexOf(String s, String search) {
        return cpIndexOf(s, search, 0);
    }
    
    public static int cpIndexOf(String s, int search, int fromIndex) {
        return cpIndexOf(s, String.valueOf(Character.toChars(search)), fromIndex);
    }

    public static int cpIndexOf(String s, String search, int fromIndex) {
        int from = cvtPosCP2Char(s, fromIndex);
        int result = s.indexOf(search, from);
        if (result != -1) {
            result = cvtPosChar2CP(s, result);
        }
        return result;
    }
    
    public static int cpLastIndexOf(String s, int search) {
        return cpLastIndexOf(s, search, -1);
    }

    public static int cpLastIndexOf(String s, String search) {
        return cpLastIndexOf(s, search, -1);
    }
    
    public static int cpLastIndexOf(String s, int search, int fromIndex) {
        return cpLastIndexOf(s, String.valueOf(Character.toChars(search)), fromIndex);
    }

    public static int cpLastIndexOf(String s, String search, int fromIndex) {
        int from;
        if (fromIndex < 0)
            from = s.length();
        else
            from = cvtPosCP2Char(s, fromIndex);
        int result = s.lastIndexOf(search, from);
        if (result != -1) {
            result = cvtPosChar2CP(s, result);
        }
        return result;
    }
    
    public static int cvtPosCP2Char(String s, int cpPos) {
        int charIndex = 0;
        int cpIndex = 0;
        if (cpPos <= 0) return 0;
        for (char c : s.toCharArray()) {
            ++charIndex;
            if (Character.isHighSurrogate(c)) {
            } else if (Character.isLowSurrogate(c)) {
                ++cpIndex;
            } else {
                ++cpIndex;
            }
            if (cpIndex == cpPos) break;
        }
        return charIndex;
    }

    public static int cvtPosChar2CP(String s, int charPos) {
        int charIndex = 0;
        int cpIndex = 0;
        if (charPos <= 0) return 0;
        for (char c : s.toCharArray()) {
            ++charIndex;
            if (Character.isHighSurrogate(c)) {
            } else if (Character.isLowSurrogate(c)) {
                ++cpIndex;
            } else {
                ++cpIndex;
            }
            if (charIndex == charPos) break;
        }
        return cpIndex;
    }

    /**
     * Creates new String that contains just the given code point.
     */
    public static String cpToString(int codePoint) {
        if (Character.charCount(codePoint) == 1) {
            return String.valueOf((char) codePoint);
        } else {
            return new String(Character.toChars(codePoint));
        }
    }

    /**
     * Returns the character (as a String) for the given code point.
     */
    public static String chr(int codePoint) {
        return cpToString(codePoint);
    }

    /**
     * Returns the character unchanged. Allows chr() on a loop variable that
     * already holds a single character (as when iterating over a string).
     */
    public static String chr(String character) {
        return character;
    }

    public static class StringCodepointsIterable implements Iterable<String> {
        private final String str;

        public class StringCodepointsIterator implements Iterator<String> {
            private int index = 0;

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

            @Override
            public boolean hasNext() {
                return index < str.length();
            }

            @Override
            public String next() {
                int codePoint = str.codePointAt(index);
                index += Character.charCount(codePoint);
                return new String(Character.toChars(codePoint));
            }
        }

        public StringCodepointsIterable(final String string) {
            str = string;
        }

        @Override
        public Iterator<String> iterator() {
            return new StringCodepointsIterator();
        }
    }

    public static String prompt(String question) {
        System.out.print(question);
        System.out.flush();
        return getline();
    }

    public static int stoiWithDefault(String s, int d) {
        try {
            return Integer.parseInt(s);
        } catch (Throwable ex) {
            return d;
        }
    }

    public static long stolWithDefault(String s, long d) {
        try {
            return Long.parseLong(s);
        } catch (Throwable ex) {
            return d;
        }
    }

    public static double stodWithDefault(String s, double d) {
        try {
            return Double.parseDouble(s);
        } catch (Throwable ex) {
            return d;
        }
    }

    public static String toHex(char i) { return toHex(i, 4); }
    public static String toHex(byte i) { return toHex(i, 2); }
    public static String toHex(short i) { return toHex(i, 4); }
    public static String toHex(int i) { return toHex(i, 8); }
    public static String toHex(long i) { return toHex(i, 16); }

    public static String toHex(long x, int output_size_in_nibbles) {
        char[] digits = {'0','1','2','3','4','5','6','7','8','9','A','B','C','D','E','F'};
    
        String result = "";
        for (int i = 0; i < output_size_in_nibbles; ++i) {    // Java ints can be 2, 4, 8, or 16 nibbles
            int d = (int)(x & 0xf);
            result = digits[d] + result;
            x >>= 4;
        }
        return result;
    }

    public static String toBase(long x) {
        return toBase(x, 10);
    }

    static private char[] digits = {'0','1','2','3','4','5','6','7','8','9','A','B','C','D','E','F','G','H','I','J','K','L','M','N','O','P','Q','R','S','T','U','V','W','X','Y','Z'};
    public static String toBase(long x, int base) {
        if (base < 2 || base > 36) return "BaseError";
        if (x == 0) return "0";
        String result = "";
        boolean neg = false;
        if (x < 0) { x = -x; neg = true; }
        while (x > 0) {
            int d = (int)(x % base);
            result = digits[d] + result;
            x = x / base;
        }
        return neg ? "-" + result : result;
    }

    public static long fromBase(String str) {
        return fromBase(str, 10);
    }

    static public String digitsStr = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    public static long fromBase(String str, int base) {
        str = str.toUpperCase();
        long result = 0;
        boolean neg = false;
        for (char c : str.toCharArray()) {
            if (c == '-') { neg = true; continue; }
            int pos = digitsStr.indexOf(c);
            if (pos != -1) {
                result *= base;
                result += pos;
            }
        }
        if (neg) result = -result;
        return result;
    }

    public enum PadAlignType {LEFT, CENTER, RIGHT};

    public static String repeat(String s, int len) {
        String temp = String.join("", Collections.nCopies(len / Utils.cpLength(s) + 1, s));
        return Utils.cpSubstring(temp, 0, len);
    }

    public static String padAlign(String s, int width) 
        { return padAlign(s, width, PadAlignType.LEFT, " ", null, null); }
    public static String padAlign(String s, int width, PadAlignType which) 
        { return padAlign(s, width, which, " ", null, null); }
    public static String padAlign(String s, int width, PadAlignType which, String c) 
        { return padAlign(s, width, which, c, null, null); }
    public static String padAlign(String s, int width, PadAlignType which, String c, String prefix) 
        { return padAlign(s, width, which, c, prefix, null); }
    public static String padAlign(String s, int width, PadAlignType which, String c, String prefix, String prefix_front) {
        String result = s;
        if (prefix != null) result = prefix + result;
        int len = width - result.length();
        if (prefix_front != null) len -= prefix_front.length();
        if (len > 0) {
            switch (which) {
                default:
                    result = result + repeat(c, len);
                    break;
                case RIGHT:
                    result = repeat(c, len) + result;
                    break;
                case CENTER:
                    result = repeat(c, (int)Math.floor(len/2.)) + result + repeat(c, (int)Math.ceil(len/2.));
                    break;
            }
        }
        if (prefix_front != null) result = prefix_front + result;
        return result;
    }

    public static String buildHeader(String header) { 
        return buildHeader(header, "*", 79); 
    }

    public static String buildHeader(String header, String c) {
        return buildHeader(header, c, 79);
    }

    public static String buildHeader(String header, String c, int width) {
        String separator = repeat(c, width);
        return "\n" + separator + "\n" + header + "\n" + separator + "\n";
    }

    private static Pattern simpleMessageFormatPattern = Pattern.compile("\\{(\\d+)\\}");
    public static String simpleMessageFormat(String fmt, Object... args) {
        Matcher m = simpleMessageFormatPattern.matcher(fmt);
        StringBuilder sb = new StringBuilder(fmt.length());
        while (m.find()) {
            int pos = Integer.parseInt(m.group(1));
            m.appendReplacement(sb, Matcher.quoteReplacement(args[pos].toString()));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static Pattern formatPattern = Pattern.compile("\\{(\\d+)(?::(?:(.)?([<>^]))?([- +])?(#)?(0)?(\\d+)?(?:\\.(\\d+))?([bBcdoxXeEfFgGs])?)?\\}");
    public static String format(String fmt, Object... args) {
        Matcher m = formatPattern.matcher(fmt);
        StringBuilder sb = new StringBuilder(fmt.length());
        while (m.find()) {
            int pos = Integer.parseInt(m.group(1));
            m.appendReplacement(sb, Matcher.quoteReplacement(
                formatReplacement(m.group(), m.group(1), m.group(2), m.group(3),
                m.group(4), m.group(5), m.group(6), m.group(7), m.group(8), 
                m.group(9), args[pos])));
        }
        m.appendTail(sb);
        return sb.toString();
    }
    
    private static String formatReplacement(String match, String posArg, String fill, String align, String sign, String alt, String zero, String widthArg, String precisionArg, String type, Object value) {
        String result = "";
        String fmt;
        int pos, precision = 0, width = 0;
        if (posArg != null) pos = Integer.parseInt(posArg);
        if (precisionArg != null) precision = Integer.parseInt(precisionArg);
        if (widthArg != null) width = Integer.parseInt(widthArg);
        if (type == null) type = "s";
        
        switch (type.toLowerCase().charAt(0)) {
            case 'b': result = toBase(Long.parseLong(value.toString()), 2); break;
            case 'c': 
                if (value instanceof Number)
                    result = new String(Character.toChars(((Number)value).intValue()));
                else
                    result = value.toString().substring(0, 1);
                break;
            case 'd': result = toBase(Long.parseLong(value.toString()), 10); break;
            case 'o': result = toBase(Long.parseLong(value.toString()), 8); break;
            case 'x': result = toBase(Long.parseLong(value.toString()), 16); break;
            case 'e':
            case 'f':
            case 'g':
                if (precisionArg != null)
                    fmt = "%." + precision + type.toLowerCase().charAt(0);
                else
                    fmt = "%" + type.toLowerCase().charAt(0);
                result = String.format(fmt, Double.parseDouble(value.toString()));
                break;
            default:
                result = value.toString();
                if (precisionArg != null)
                    result = result.substring(0, Math.min(result.length(), precision));
                break;
        }

        String prefix = "";
        String prefix_front = null;

        if ("bdoxefgBXEFG".indexOf(type) >= 0 && result.charAt(0) == '-') {
            prefix = "-";
            result = result.substring(1,result.length());
        }
        if (sign != null && "bdoxefgBXEFG".indexOf(type) >= 0) {
            if (" +".indexOf(sign) >= 0 && !prefix.equals("-"))
                prefix = sign;
        }
        if (alt != null && "boxBX".indexOf(type) >= 0) {
            switch (type.toLowerCase().charAt(0)) {
                case 'b': prefix += "0b"; break;
                case 'o': if (!result.equals("0")) prefix += "0"; break;
                case 'x': prefix += "0x"; break;
            }
        }

        String padAlignchar = " ";
        PadAlignType padAligntype = PadAlignType.RIGHT;
        if (widthArg != null) {
            if (type.charAt(0) == 'c' || type.charAt(0) == 's') {
                padAligntype = PadAlignType.LEFT;
            }
            if (fill != null) {
                padAlignchar = uniAt(fill, 0);
            }
            if (align != null) {
                switch (align.charAt(0)) {
                    default:
                        padAligntype = PadAlignType.LEFT;
                        break;
                    case '^':
                        padAligntype = PadAlignType.CENTER;
                        break;
                    case '>':
                        padAligntype = PadAlignType.RIGHT;
                        break;
                }
            }
            if (zero != null && "bdoxBX".indexOf(type) >= 0) {
                padAligntype = PadAlignType.RIGHT;
                padAlignchar = "0";
                prefix_front = prefix;
                prefix = null;
            }
            result = padAlign(result, width, padAligntype, padAlignchar, prefix, prefix_front);
        } else {
            if (prefix != null)
                result = prefix + result;
        }
        if ("BXEFG".indexOf(type) >= 0) result = result.toUpperCase();
        else if ("bxefg".indexOf(type) >= 0) result = result.toLowerCase();

        return result;
    }
    
    public static String exec(String command) throws IOException {
        StringBuilder result = new StringBuilder();
//            Process process = Runtime.getRuntime().exec(command);
        String[] commandParts = command.split(" ");
        ProcessBuilder processBuilder = new ProcessBuilder(commandParts);
        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();

        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        String line;
        while ((line = reader.readLine()) != null) {
            result.append(line);
            result.append('\n');
        }
        reader.close();
        return result.toString();
    }
    
    public static String exceptionMessage(Throwable ex) {
        return ex.getClass().getSimpleName() + ": " + ex.getMessage();
    }

    public static <T extends Comparable<? super T>> List<T> sort(List<T> list) {
        List<T> newList = new ArrayList<>(list);
        Collections.sort(newList);
        return newList;
    }

    public static <T extends Comparable<? super T>> List<T> sort(Set<T> set) {
        List<T> newList = set.stream().collect(Collectors.toList());
        Collections.sort(newList);
        return newList;
    }

    public static boolean contains(String re, String search) {
        return contains(Pattern.compile(re), search);
    }

    public static boolean contains(Pattern re, String search) {
        Matcher matcher = re.matcher(search);
        return matcher.find();
    }

    public static List<String> findFirst(String reStr, String search) {
        Pattern re = Pattern.compile(reStr);
        return findFirst(re, search);
    }

    public static List<String> findFirst(Pattern re, String search) {
        Matcher matcher = re.matcher(search);
        ArrayList<String> results = new ArrayList<String>();
        if (matcher.find()){
            for (int i = 0; i <= matcher.groupCount(); ++i) {
                results.add((matcher.group(i)));
            }
        }
        return results;
    }

    public static List<String> findAll(String reStr, String search) {
        Pattern re = Pattern.compile(reStr);
        return findAll(re, search);
    }

    public static List<String> findAll(Pattern re, String search) {
        Matcher matcher = re.matcher(search);
        ArrayList<String> results = new ArrayList<String>();
        while (matcher.find()){
            results.add((matcher.group()));
        }
        return results;
    }
}