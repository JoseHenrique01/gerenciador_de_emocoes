package com.mindlog.model;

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
@Table(name = "registro_emocao")
public class RegistroEmocao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Emocao emocao;

    @Column(nullable = false)
    private Integer intensidade;

    @Column(length = 100)
    private String gatilho;

    @Column(length = 500)
    private String nota;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dataHora;

    // Exigido pelo JPA
    protected RegistroEmocao() {
    }

    public RegistroEmocao(Emocao emocao, Integer intensidade, String gatilho, String nota) {
        atualizar(emocao, intensidade, gatilho, nota);
        this.dataHora = LocalDateTime.now();
    }

    public void atualizar(Emocao emocao, Integer intensidade, String gatilho, String nota) {
        this.emocao = emocao;
        this.intensidade = intensidade;
        this.gatilho = gatilho;
        this.nota = nota;
    }

    public Long getId() {
        return id;
    }

    public Emocao getEmocao() {
        return emocao;
    }

    public Integer getIntensidade() {
        return intensidade;
    }

    public String getGatilho() {
        return gatilho;
    }

    public String getNota() {
        return nota;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }
}
