/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.client.lib;

/**
 *
 * @author LMO-PC
 */
public class StringUtils {

    static private char[] abcCyr = {'а', 'б', 'в', 'г', 'д', 'е', 'ё', 'ж', 'з', 'и', 'й', 'к', 'л', 'м', 'н', 'о', 'ө', 'п', 'р', 'с', 'т', 'у', 'ү', 'ф', 'х', 'ц', 'ч', 'ш', 'щ', 'ъ', 'ы', 'ь', 'э', 'ю', 'я', 'А', 'Б', 'В', 'Г', 'Д', 'Е', 'Ё', 'Ж', 'З', 'И', 'Й', 'К', 'Л', 'М', 'Н', 'О', 'Ө', 'П', 'Р', 'С', 'Т', 'У', 'Ү', 'Ф', 'Х', 'Ц', 'Ч', 'Ш', 'Щ', 'Ъ', 'Ы', 'Ь', 'Э', 'Ю', 'Я'};
    static private String[] abcLat = {"a", "b", "v", "g", "d", "e", "yo", "j", "z", "i", "i", "k", "l", "m", "n", "o", "u", "p", "r", "s", "t", "u", "u", "f", "kh", "ts", "ch", "sh", "sch", "", "ii", "i", "e", "yu", "ya", "A", "B", "V", "G", "D", "YE", "YO", "J", "Z", "I", "I", "K", "L", "M", "N", "O", "U", "P", "R", "S", "T", "U", "U", "F", "Kh", "Ts", "Ch", "Sh", "Sch", "", "Ii", "I", "E", "Yu", "Ya"};

    public static String decapitalize(String name) {
        if (name == null || name.length() == 0) {
            return name;
        }
        if (name.length() > 1
                && Character.isUpperCase(name.charAt(1))
                && Character.isUpperCase(name.charAt(0))) {

            return name;
        }
        char chars[] = name.toCharArray();
        chars[0] = Character.toLowerCase(chars[0]);
        return new String(chars);
    }

    public static String capitalize(String name) {
        if (name == null || name.length() == 0) {
            return name;
        }
        char chars[] = name.toCharArray();
        chars[0] = Character.toUpperCase(chars[0]);
        return new String(chars);
    }

    public static String join(String splitter, Object... os) {
        StringBuilder sb = new StringBuilder();
        for (Object o : os) {
            if (o != null) {
                if (sb.length() != 0) {
                    sb.append(splitter);
                }
                sb = sb.append(o);
            }
        }
        return sb.toString();
    }

    public static String transliterate(String message) {
        StringBuilder builder = new StringBuilder();
        Boolean isFound = false;
        for (int i = 0; i < message.length(); i++) {
            isFound = false;
            for (int x = 0; x < abcCyr.length; x++) {
                if (message.charAt(i) == abcCyr[x]) {
                    builder.append(abcLat[x]);
                    isFound = true;
                }
            }
            if (!isFound) {
                builder.append(message.charAt(i));
            }
        }
        return builder.toString();
    }

    public static void main(String args[]) {
        System.out.println(StringUtils.join(",", "a", "b", "c", null, "d"));
    }
}
