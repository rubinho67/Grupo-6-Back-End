package br.com.ifmt.liberacao.model;

import java.time.DayOfWeek;
import java.time.LocalDate;

public enum DiaSemana {

    SEGUNDA("Segunda-feira", DayOfWeek.MONDAY),
    TERCA("Terça-feira", DayOfWeek.TUESDAY),
    QUARTA("Quarta-feira", DayOfWeek.WEDNESDAY),
    QUINTA("Quinta-feira", DayOfWeek.THURSDAY),
    SEXTA("Sexta-feira", DayOfWeek.FRIDAY),
    SABADO("Sábado", DayOfWeek.SATURDAY);

    private final String rotulo;
    private final DayOfWeek dayOfWeek;

    DiaSemana(String rotulo, DayOfWeek dayOfWeek) {
        this.rotulo = rotulo;
        this.dayOfWeek = dayOfWeek;
    }

    public String getRotulo() {
        return rotulo;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    // Descobre o dia da semana de uma data (domingo não tem aula: retorna null)
    public static DiaSemana deData(LocalDate data) {
        for (DiaSemana d : values()) {
            if (d.dayOfWeek == data.getDayOfWeek()) {
                return d;
            }
        }
        return null;
    }

}
