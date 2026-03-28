package dreamdev.moniepoint.utils;

/**
 * Stateless input validation utility.
 *
 * <p>All validation rules live here so they can be reused across
 * service classes and unit-tested in isolation.</p>
 */
public final class Validator {

    private static final String EMAIL_REGEX = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
    private static final int MIN_PASSWORD_LENGTH = 6;

    /** Utility class — no instances allowed. */
    private Validator() {}

    /**
     * Validates an email address against a standard pattern.
     *
     * @param email the email to validate
     * @return true if the email is well-formed
     */
    public static boolean isValidEmail(String email) {
        return email != null && email.matches(EMAIL_REGEX);
    }

    /**
     * Validates that a password meets the minimum length requirement.
     *
     * @param password the password to validate
     * @return true if the password is long enough
     */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= MIN_PASSWORD_LENGTH;
    }

    /**
     * Checks that a string field is neither null nor blank.
     *
     * @param value the string to check
     * @return true if the string has content
     */
    public static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Confirms that two password strings are identical.
     *
     * @param password        the original password
     * @param confirmPassword the confirmation password
     * @return true if both strings match
     */
    public static boolean passwordsMatch(String password, String confirmPassword) {
        return password != null && password.equals(confirmPassword);
    }
}
