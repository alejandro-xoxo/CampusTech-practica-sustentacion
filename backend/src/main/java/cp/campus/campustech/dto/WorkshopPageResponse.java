package cp.campus.campustech.dto;

import java.util.List;

// EJERCICIO 16: una página del catálogo. Es un record propio en vez de devolver Page,
// así el JSON solo trae lo que hace falta.
public record WorkshopPageResponse(
        List<WorkshopResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
