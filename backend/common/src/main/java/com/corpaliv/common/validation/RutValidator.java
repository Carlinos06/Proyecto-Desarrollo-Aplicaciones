package com.corpaliv.common.validation;

/**
 * Valida el RUT chileno con su digito verificador.
 */
public final class RutValidator {

    private RutValidator() {
    }

    public static boolean isValid(String rut) {
        if (rut == null) {
            return false;
        }
        String clean = rut.replace(".", "").replace("-", "").trim().toUpperCase();
        if (clean.length() < 2 || !clean.substring(0, clean.length() - 1).matches("\\d+")) {
            return false;
        }

        char providedDv = clean.charAt(clean.length() - 1);
        String body = clean.substring(0, clean.length() - 1);
        int sum = 0;
        int multiplier = 2;

        for (int i = body.length() - 1; i >= 0; i--) {
            sum += Character.digit(body.charAt(i), 10) * multiplier;
            multiplier = multiplier == 7 ? 2 : multiplier + 1;
        }

        int remainder = 11 - (sum % 11);
        char expected = remainder == 11 ? '0' : remainder == 10 ? 'K' : Character.forDigit(remainder, 10);
        return providedDv == expected;
    }
}
