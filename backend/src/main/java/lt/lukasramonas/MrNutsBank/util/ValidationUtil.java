package lt.lukasramonas.MrNutsBank.util;

import java.util.regex.Pattern;

public class ValidationUtil {

    public static final String emailPattern = "^(?=.{1,64}@)[\\p{L}0-9_-]+(\\.[\\p{L}0-9_-]+)*@[^-][\\p{L}0-9-]+(\\.[\\p{L}0-9-]+)*(\\.\\p{L}{2,})$";

    public static boolean validEmail(String email){
        return Pattern.compile(emailPattern)
                .matcher(email)
                .matches();
    }

    public static boolean validName(String name){
        return name.trim().length() >= 3;
    }

    public static boolean matchesPattern(String statement, String pattern){
        return Pattern.compile(pattern)
                .matcher(statement)
                .matches();
    }
}