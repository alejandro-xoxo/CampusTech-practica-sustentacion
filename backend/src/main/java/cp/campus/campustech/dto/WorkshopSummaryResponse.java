package cp.campus.campustech.dto;

// EJERCICIO 9: un record solo guarda datos. Java crea el constructor y los métodos para leerlos.
public record WorkshopSummaryResponse(
        long total,
        long programados,
        long enCurso,
        long finalizados,
        long cancelados
) {
}
