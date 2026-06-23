package com.example.projetperso;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.projetperso.api.ApiClient;
import com.example.projetperso.model.Offre;
import com.example.projetperso.ui.postulation;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OffreDetailActivity extends AppCompatActivity {

    private TextView tvTitre, tvEntreprise, tvDescription;
    private Button btnPostuler;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_offre_detail);

        // Liaison avec le XML
        tvTitre = findViewById(R.id.detail_titre);
        tvEntreprise = findViewById(R.id.detail_entreprise);
        tvDescription = findViewById(R.id.detail_description);
        btnPostuler = findViewById(R.id.btn_postuler);


        // Récupérer l'ID envoyé par la page précédente
        int idOffre = getIntent().getIntExtra("offre_id", -1);

        // AJOUTE CE LOG pour vérifier si l'ID arrive bien de la page précédente
        android.util.Log.d("DEBUG_TRANSFERT", "ID reçu de l'intent : " + idOffre);

        if (idOffre != -1) {
            chargerDetails(idOffre);
        } else {
        // Si tu vois ce message, le problème est dans l'étape 2 ci-dessous
        Toast.makeText(this, "Erreur : ID non transmis !", Toast.LENGTH_SHORT).show();
    }

        btnPostuler.setOnClickListener(v -> {
            Intent intent = new Intent(OffreDetailActivity.this, postulation.class);
            intent.putExtra("offre_id", idOffre);
            startActivity(intent);
        });


    }
    private void chargerDetails(int id) {
        ApiClient.getApi().getOffreById(id).enqueue(new Callback<Offre>() {
            @Override
            public void onResponse(Call<Offre> call, Response<Offre> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Offre o = response.body();
                   // tvTitre.setText("TEST TITRE FORCE");
                    // tvDescription.setText("SI TU VOIS CA, LE XML EST BON");
                   // tvTitre.setTextColor(android.graphics.Color.GREEN);
                    tvTitre.setText(o.getTitre());
                    tvEntreprise.setText(o.getEntreprise());
                    tvDescription.setText(o.getDescription());
                }else {
                    // SI ÇA RATE, ON VEUT SAVOIR POURQUOI :
                    String message = "Erreur serveur : " + response.code();
                    Toast.makeText(OffreDetailActivity.this, message, Toast.LENGTH_LONG).show();
                    android.util.Log.e("DETAIL_ERR", "Code : " + response.code() + " / " + response.message());
                }
            }

            @Override
            public void onFailure(Call<Offre> call, Throwable t) {
                Toast.makeText(OffreDetailActivity.this, "Erreur de chargement", Toast.LENGTH_SHORT).show();
            }
        });
    }
}