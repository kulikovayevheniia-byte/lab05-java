package attendance;

/** Спільні перевірки вхідних даних (виокремлено рефакторингом у ЛР3). */
final class Validation {
    private Validation() { }

    static String requireText(String value, String name) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(name + " не може бути порожнім");
        return value.trim();
    }
}
