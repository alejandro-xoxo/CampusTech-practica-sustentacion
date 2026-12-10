package cp.campus.campustech.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "workshops_rating")
public class Workshop {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer puntuacion;

    @Column(nullable = false, length = 200)
    private String comentario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workshop_id", nullable = false)
    private Workshop workshop;


    protected WorkshopRating() {
    }

    public WorkshopRatig(Integer puntuacion, String cometario,User user, Workshop workshop) {
        this.puntuacion = puntuacion;
        this.comentario = comentario;
        this.user = user;
        this.workshop = workshop;
    }

    public Long getId() {
        return id;
    }

    public int getPuntuacion() {
        return puntuacion;
    }

    public String getComentario() {
        return comentario;
    }

    public User getUser() {
        return user;
    }

    public Workshop getWorkshop() {
        return workshop;
    }

    public void setPuntuacion(int puntuacion) { this.puntuacion = puntuacion; }
    public void setDescription(String description) { this.comentario =comentario; }

}
