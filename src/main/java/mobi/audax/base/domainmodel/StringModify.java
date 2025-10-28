package mobi.audax.base.domainmodel;

public class StringModify {

    public static String removeFristLastCaracter(String str) {
        str = str.substring(1);
        str = str.substring(0, str.length() - 1);
        return str;
    }
}
