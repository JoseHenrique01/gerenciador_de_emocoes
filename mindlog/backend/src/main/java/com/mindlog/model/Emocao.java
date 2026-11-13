package com.mindlog.model;

public enum Emocao {

    ALEGRIA("Alegria"),
    TRISTEZA("Tristeza"),
    RAIVA("Raiva"),
    MEDO("Medo"),
    ANSIEDADE("Ansiedade"),
    CALMA("Calma"),
    CANSACO("Cansaço"),
    GRATIDAO("Gratidão");

    private final String nome;

    Emocao(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }
}
