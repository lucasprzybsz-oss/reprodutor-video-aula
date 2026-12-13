package com.example.reprodutoraula.util;

import java.util.Locale;

public final class TimeFormatter {

    private TimeFormatter() {
    }

    public static String formatar(int milissegundos) {

        int segundosTotais = milissegundos / 1000;

        int minutos = segundosTotais / 60;
        int segundos = segundosTotais % 60;

        return String.format(
                Locale.getDefault(),
                "%02d:%02d",
                minutos,
                segundos
        );
    }
}