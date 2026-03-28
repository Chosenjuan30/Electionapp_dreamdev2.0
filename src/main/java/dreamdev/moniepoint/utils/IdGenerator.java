package dreamdev.moniepoint.utils;

import java.util.UUID;

/**
 * Centralized utility for generating unique identifiers.
 *
 * <p>Using a dedicated utility means the ID strategy can be swapped
 * (e.g., from UUID to a sequential counter or a distributed ID scheme)
 * without touching business logic.</p>
 */
public final class IdGenerator {

    /** Utility class — no instances allowed. */
    private IdGenerator() {}

    /**
     * Generates a new random UUID string.
     *
     * @return a unique string identifier
     */
    public static String generateId() {
        return UUID.randomUUID().toString();
    }
}
