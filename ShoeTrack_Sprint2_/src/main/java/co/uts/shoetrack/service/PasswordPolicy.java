package co.uts.shoetrack.service;
public final class PasswordPolicy {
    private PasswordPolicy() {}
    public static void validate(String password) {
        if(password==null || password.length()<8 || password.length()>72 ||
                !password.matches(".*[A-Z].*") || !password.matches(".*[a-z].*") ||
                !password.matches(".*[0-9].*") || !password.matches(".*[^A-Za-z0-9].*")) {
            throw new IllegalArgumentException("La contraseña debe tener 8 a 72 caracteres, mayúscula, minúscula, número y símbolo");
        }
    }
}
