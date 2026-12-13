package com.example.reprodutoraula.audio;

public final class AudioContract {

    private AudioContract() {}

    // Comandos

    public static final String ACTION_PLAY =
            "com.example.reprodutoraula.PLAY";

    public static final String ACTION_STOP =
            "com.example.reprodutoraula.STOP";

    public static final String ACTION_GET_ESTADO =
            "com.example.reprodutoraula.GET_ESTADO";

    // Eventos

    public static final String ACTION_PROGRESSO =
            "com.example.reprodutoraula.PROGRESSO";

    // Chaves dos dados

    public static final String EXTRA_AUDIO_ID = "audioId";
    public static final String EXTRA_TITULO = "titulo";
    public static final String EXTRA_POSICAO = "posicao";
    public static final String EXTRA_DURACAO = "duracao";
    public static final String EXTRA_REPRODUZINDO = "reproduzindo";
}