package com.example.pfi_2026_2;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.pfi_2026_2.databinding.ActivityCourseBinding;

import java.util.ArrayList;
import java.util.List;

public class CourseActivity extends AppCompatActivity {

    private ActivityCourseBinding binding;
    private final List<Animator> animations = new ArrayList<>();

    // Les vues des 4 pistes, dans l'ordre du layout (piste 1 à 4).
    // Chaque escargot a toujours la même piste : la piste 1 (indice 0) est celle du 1er escargot
    // de EscargotsDonnees (Flash), la piste 2 (indice 1) celle du 2e (Turbo), etc.
    // indexPiste(escargot) donne l'indice d'un escargot pour ces tableaux.
    private TextView[] tvNoms;
    private FrameLayout[] flPistes;
    private ImageView[] ivEscargots;

    private Competition competition;
    private CourseMoteur moteur;
    private AlertDialog dialogue;
    private boolean detruite;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCourseBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        competition = Competition.getInstance();
        if (competition.getChoix() == null) {
            finish();
            return;
        }

        lierPistes();
        preparerCourse();
    }

    private void lierPistes() {
        // TODO 2 : remplir les 3 tableaux avec les vues des pistes 1 à 4, dans l'ordre
    }

    private int indexPiste(Escargot escargot) {
        return EscargotsDonnees.getEscargots().indexOf(escargot);
    }

    private void preparerCourse() {
        binding.tvTitreCourse.setText(R.string.titre_course_unique);

        for (Escargot escargot : competition.getEnCourse()) {
            int i = indexPiste(escargot);
            // TODO 3 : afficher le nom de l'escargot et appliquer sa couleur
        }

        binding.llPistes.post(this::animerDepart);
    }

    private void animerDepart() {
        if (detruite) {
            return;
        }
        List<Animator> entrees = new ArrayList<>();
        int index = 0;
        for (Escargot escargot : competition.getEnCourse()) {
            ImageView ivEscargot = ivEscargots[indexPiste(escargot)];
            // TODO 4 : créer l'animation d'entrée de l'escargot et l'ajouter à la liste entrees

            //entree.setStartDelay(index * 120L);   // décale le départ des escargots
            //entrees.add(entree);   // ajoute l'animation à la liste des entrées
            index++;
        }

        AnimatorSet depart = new AnimatorSet();
        depart.playTogether(entrees);
        depart.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                animations.remove(animation);
                if (!detruite) {
                    demarrerCourse();
                }
            }
        });
        animations.add(depart);
        depart.start();
    }

    private void demarrerCourse() {
        // TODO 5 : créer le moteur avec l'activité comme listener, puis démarrer la course
    }

    private void afficherResultat(List<Escargot> classement) {
        List<String> lignes = new ArrayList<>();
        int rangChoix = 0;
        for (int i = 0; i < classement.size(); i++) {
            Escargot escargot = classement.get(i);
            lignes.add(getString(R.string.ligne_classement, i + 1, escargot.getNom()));
            if (escargot.equals(competition.getChoix())) {
                rangChoix = i + 1;
            }
        }
        String texteClassement = TextUtils.join("\n", lignes);

        // TODO 7 : afficher le dialogue du résultat et le garder dans l'attribut dialogue
    }

    @Override
    protected void onDestroy() {
        detruite = true;
        // TODO 8 : fermer le dialogue s'il est affiché et arrêter le moteur s'il existe
        for (Animator animation : new ArrayList<>(animations)) {
            animation.cancel();
        }
        super.onDestroy();
    }
}
