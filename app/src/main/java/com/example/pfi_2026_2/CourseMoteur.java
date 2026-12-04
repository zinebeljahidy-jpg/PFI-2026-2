package com.example.pfi_2026_2;

import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Moteur de course simple : tout se passe sur le thread principal.
 * À chaque pas (aux 400 ms), chaque escargot encore en course avance d'une valeur aléatoire.
 */
public class CourseMoteur {

    public interface CourseListener {
        void onProgression(Escargot escargot, int position, long dureeMs);

        void onCourseTerminee(List<Escargot> classement);
    }

    public static final int DISTANCE = 100;

    private static final long INTERVALLE_MS = 400;

    private final List<Escargot> participants;
    private final CourseListener listener;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private final Map<Integer, Integer> positions = new HashMap<>();
    private final List<Escargot> arrivees = new ArrayList<>();
    private final Runnable pas = this::avancer;

    private boolean enCours;

    public CourseMoteur(List<Escargot> participants, CourseListener listener) {
        this.participants = new ArrayList<>(participants);
        this.listener = listener;
    }

    public void demarrer() {
        enCours = true;
        for (Escargot escargot : participants) {
            positions.put(escargot.getId(), 0);
        }
        handler.postDelayed(pas, INTERVALLE_MS);
    }

    public void arreter() {
        enCours = false;
        handler.removeCallbacks(pas);
    }

    private void avancer() {
        if (!enCours) {
            return;
        }
        List<Escargot> ordre = new ArrayList<>(participants);
        Collections.shuffle(ordre, random);
        for (Escargot escargot : ordre) {
            int position = positions.get(escargot.getId());
            if (position >= DISTANCE) {
                continue;
            }
            position = Math.min(DISTANCE, position + 1 + random.nextInt(6));
            positions.put(escargot.getId(), position);
            listener.onProgression(escargot, position, INTERVALLE_MS);
            if (position >= DISTANCE) {
                arrivees.add(escargot);
            }
        }

        if (arrivees.size() == participants.size()) {
            enCours = false;
            listener.onCourseTerminee(new ArrayList<>(arrivees));
        } else {
            handler.postDelayed(pas, INTERVALLE_MS);
        }
    }
}
