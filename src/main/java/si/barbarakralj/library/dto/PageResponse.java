package si.barbarakralj.library.dto;

import java.util.List;

/**
 * Generic paginated response wrapper. Provides page metadata
 * alongside the content list for client-side pagination controls.
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {}
