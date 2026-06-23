package com.example.projetperso.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.projetperso.R;
import com.example.projetperso.api.ApiClient;
import com.example.projetperso.model.Candidature;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Response;
import retrofit2.Call;
import retrofit2.Callback;

public class postulation extends AppCompatActivity {

    private EditText etMessage, etCv; // Renommé pour plus de clarté
    private Button btnSoumettre;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.formulaire_postulation);
        etMessage = findViewById(R.id.et_message);
        etCv = findViewById(R.id.et_cv);
        btnSoumettre = findViewById(R.id.btn_soumettre);

        btnSoumettre.setOnClickListener(v -> {

            String msgSaisi = etMessage.getText().toString().trim();
            String lienCv = etCv.getText().toString().trim();

            Log.d("POSTULATION", "Message = " + msgSaisi);
            Log.d("POSTULATION", "CV = " + lienCv);

            int idOffre = getIntent().getIntExtra("offre_id", -1);
            Log.d("POSTULATION", "idOffre = " + idOffre);

            SharedPreferences prefs = getSharedPreferences("APP_PREFS", Context.MODE_PRIVATE);
            int idUser = prefs.getInt("USER_ID", -1);

            Log.d("POSTULATION", "idUser = " + idUser);

            String offreIri = "/api/offres/" + idOffre;
            String userIri = "/api/users/" + idUser;

            Log.d("POSTULATION", "offreIri = " + offreIri);
            Log.d("POSTULATION", "userIri = " + userIri);

            Candidature maCandidature =
                    new Candidature(msgSaisi, lienCv, offreIri, userIri);

            Log.d("POSTULATION", "Objet candidature créé");

            ApiClient.getApi().postCandidature(maCandidature)
                    .enqueue(new Callback<Candidature>() {

                        @Override
                        public void onResponse(Call<Candidature> call,
                                               Response<Candidature> response) {

                            Log.d("POSTULATION", "Code HTTP = " + response.code());

                            if (response.isSuccessful()) {
                                Log.d("POSTULATION", "Candidature envoyée !");
                                new AlertDialog.Builder(postulation.this)
                                        .setTitle("Succès")
                                        .setMessage("Votre candidature a bien été envoyée.")
                                        .setPositiveButton("OK", (dialog, which) -> finish())
                                        .show();
                            } else {

                                try {
                                    String erreur = response.errorBody().string();

                                    Log.e("POSTULATION", "Erreur API = " + erreur);

                                } catch (Exception e) {
                                    Log.e("POSTULATION",
                                            "Impossible de lire errorBody",
                                            e);
                                }
                            }
                        }

                        @Override
                        public void onFailure(Call<Candidature> call, Throwable t) {

                            Log.e("POSTULATION",
                                    "Erreur Retrofit",
                                    t);
                        }
                    });
        });
    }
}