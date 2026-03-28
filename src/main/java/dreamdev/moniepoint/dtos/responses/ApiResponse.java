package dreamdev.moniepoint.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Generic API response wrapper used across all operations.
 * Provides a consistent structure: a status flag, a message, and an optional data payload.
 *
 * @param <T> the type of data payload (use {@link Void} when there is no data)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    /** Indicates whether the operation succeeded. */
    private boolean success;

    /** A human-readable description of the result. */
    private String message;

    /** The result data payload; may be null for operations that return no data. */
    private T data;

    /**
     * Convenience factory for a successful response with data.
     *
     * @param message success message
     * @param data    response payload
     * @param <T>     type of the payload
     * @return a successful ApiResponse
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }

    /**
     * Convenience factory for a successful response without data.
     *
     * @param message success message
     * @param <T>     type placeholder
     * @return a successful ApiResponse with no data
     */
    public static <T> ApiResponse<T> success(String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .build();
    }

    /**
     * Convenience factory for a failed response.
     *
     * @param message error description
     * @param <T>     type placeholder
     * @return a failed ApiResponse
     */
    public static <T> ApiResponse<T> failure(String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .build();
    }
}
