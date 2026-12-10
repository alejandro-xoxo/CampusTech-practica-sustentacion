package cp.campus.campustech.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class RatingRequest {

    @NotNull
    @Min(1)
    @Max(5)
    private int puntuacion;

    @NotNull
    @Size(max = 200)
    private String comentario;

    @NotBlank
    @Size(max = 120)
    private String mentorName;

    @NotBlank
    @Size(max = 100)
    private String category;

    @NotNull
    @Future
    private LocalDateTime scheduledAt;

    @Positive
    private int maxCapacity;

    public int getPuntuacion() { return puntuacion; }
    public String getComentario() { return comentario; }

    public void setPuntuacion(String puntuacion) { this.puntuacion = puntuacion; }
    public void setDescription(String description) { this.comentario =comentario; }
}
