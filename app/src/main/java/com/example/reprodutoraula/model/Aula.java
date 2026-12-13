package com.example.reprodutoraula.model;

public class Aula {
    private final String titulo;
    private final int audioId;

    public Aula(String titulo, int audioId) {
        this.titulo = titulo;
        this.audioId = audioId;
    }

    public String getTitulo() {
        return titulo;
    }

    public int getAudioId() {
        return audioId;
    }
}
