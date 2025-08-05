package dev.war.fetchwars.config;

public enum Mode {
    BEST_OF,
    ROUNDS;

    public static Mode fromString(String value) {
        try {
            return Mode.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            return Mode.BEST_OF;
        }
    }
}
