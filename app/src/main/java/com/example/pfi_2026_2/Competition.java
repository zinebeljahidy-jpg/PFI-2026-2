package com.example.pfi_2026_2;

import java.util.ArrayList;
import java.util.List;

public class Competition {

    private static Competition instance;

    private final List<Escargot> enCourse = new ArrayList<>();
    private Escargot choix;

    private Competition() {
    }

    public static Competition getInstance() {
        if (instance == null) {
            instance = new Competition();
        }
        return instance;
    }

    public void demarrer(List<Escargot> escargots, Escargot choix) {
        enCourse.clear();
        enCourse.addAll(escargots);
        this.choix = choix;
    }

    public List<Escargot> getEnCourse() {
        return enCourse;
    }

    public Escargot getChoix() {
        return choix;
    }
}
