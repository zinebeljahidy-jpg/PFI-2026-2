package com.example.pfi_2026_2;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.pfi_2026_2.databinding.ActivityCourseBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

public class CourseActivity extends AppCompatActivity implements CourseMoteur.CourseListener {

    private ActivityCourseBinding binding;

    private static final String TAG = "MainActivityCourse";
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
    private CourseMoteur moteur2;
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

        ///Tableau 01 : private TextView[] tvNoms;
        tvNoms = new TextView[4];
        tvNoms[0] = binding.tvNomPiste1;
        tvNoms[1] = binding.tvNomPiste2;
        tvNoms[2] = binding.tvNomPiste3;
        tvNoms[3] = binding.tvNomPiste4;

        ///Tableau 02 : private FrameLayout[] flPistes;
        flPistes = new FrameLayout[4];
        flPistes[0] = binding.flPiste1;
        flPistes[1] = binding.flPiste2;
        flPistes[2] = binding.flPiste3;
        flPistes[3] = binding.flPiste4;


        ///Tableau 03 : private ImageView[] ivEscargots;
        ivEscargots = new ImageView[4];
        ivEscargots[0] = binding.ivEscargot1;
        ivEscargots[1] = binding.ivEscargot2;
        ivEscargots[2] = binding.ivEscargot3;
        ivEscargots[3] = binding.ivEscargot4;


    }

    private int indexPiste(Escargot escargot) {
        return EscargotsDonnees.getEscargots().indexOf(escargot);
    }

    private void preparerCourse() {
        binding.tvTitreCourse.setText(R.string.titre_course_unique);

        for (Escargot escargot : competition.getEnCourse()) {
            int i = indexPiste(escargot);
            // TODO 3 : afficher le nom de l'escargot et appliquer sa couleur

            ivEscargots[i].setColorFilter(escargot.getCouleur()); /// mettre la couleur
            if (i == competition.getChoix().getId() - 1) {
                tvNoms[i].setText(getString(R.string.nom_piste_choix, escargot.getNom())); ///Ajouter le nom
            } else {
                tvNoms[i].setText(escargot.getNom()); ///Ajouter le nom
            }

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

            ObjectAnimator entree = ObjectAnimator.ofFloat(ivEscargot, "translationX", -300f, 0f);
            entree.setDuration(500);
            entree.setStartDelay(index * 120L);   // décale le départ des escargots
            entrees.add(entree);   // ajoute l'animation à la liste des entrées*/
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

        moteur = new CourseMoteur(competition.getEnCourse(), this);
        moteur.demarrer();

    }

    @Override
    public void onProgression(Escargot escargot, int position, long dureeMs) {

        if (detruite) {

            return;
        }
        int i = indexPiste(escargot);
        float largeurUtile = flPistes[i].getWidth() - ivEscargots[i].getWidth();
        float cible = largeurUtile * position / CourseMoteur.DISTANCE;
        ObjectAnimator deplacement = ObjectAnimator.ofFloat(ivEscargots[i], "translationX", cible);
        deplacement.setDuration(dureeMs);
        deplacement.setInterpolator(new LinearInterpolator());
        deplacement.setAutoCancel(true);
        deplacement.start();


    }

    @Override
    public void onCourseTerminee(List<Escargot> classement) {

        if (detruite) {
            return;
        }
        afficherResultat(classement);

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

        dialogue = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_resultat_titre)
                .setMessage(getString(R.string.dialog_resultat_message, texteClassement, competition.getChoix().getNom(), rangChoix))
                .setPositiveButton(R.string.retour_accueil, (dialogInterface, button) ->
                {
                    finish();
                })
                .setCancelable(false)
                .show();


    }

    @Override
    protected void onDestroy() {
        detruite = true;
        // TODO 8 : fermer le dialogue s'il est affiché et arrêter le moteur s'il existe
        for (Animator animation : new ArrayList<>(animations)) {
            animation.cancel();
        }
        super.onDestroy();

        ///fermer le dialogue s'il est affiché

        if (dialogue.isShowing()){
            dialogue.dismiss();
        }

        ///arrêter le moteur s'il existe

        if (moteur != null) {
            moteur.arreter();
        }

    }


}
