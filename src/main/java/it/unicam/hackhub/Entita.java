package it.unicam.hackhub;

import jakarta.persistence.*;

@MappedSuperclass
public abstract class Entita {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long id() {
        return id;
    }
}
