package com.example.Event.Management.System.validation;

public final class RegexPatterns {

    private RegexPatterns() {
    }

    public static final String EMAIL = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    // At least 8 chars, 1 upper, 1 lower, 1 digit, 1 special
    public static final String PASSWORD = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";

    public static final String NAME = "^[A-Za-z ]{2,50}$";

    public static final String TITLE = "^[A-Za-z0-9 ,.'-]{3,100}$";

    public static final String LOCATION = "^[A-Za-z0-9 ,.'-]{3,150}$";
}

