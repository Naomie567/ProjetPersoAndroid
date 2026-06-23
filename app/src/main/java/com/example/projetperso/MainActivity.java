package com.example.projetperso;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projetperso.api.ApiClient;
import com.example.projetperso.model.HydraCollection;
import com.example.projetperso.model.Offre;
import com.example.projetperso.model.User;
import com.example.projetperso.ui.OffreAdapter;
import com.example.projetperso.ui.ProfilActivity;

public class MainActivity extends AppCompatActivity {
private TextView tvUsername;
//private rv rvOffres;
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        tvUsername = findViewById(R.id.tv_username);
        // =======================================================
        // 1. GESTION DE L'UTILISATEUR CONNECTÉ
        // =======================================================
        //TextView tvUsername = findViewById(R.id.tv_username);

        SharedPreferences prefs = getSharedPreferences("APP_PREFS", Context.MODE_PRIVATE);
        int userId = prefs.getInt("USER_ID", -1);

        if (userId != -1) {
            ApiClient.getApi().getUserById(userId).enqueue(new retrofit2.Callback<com.example.projetperso.model.User>() {
                @Override
                public void onResponse(retrofit2.Call<com.example.projetperso.model.User> call, retrofit2.Response<com.example.projetperso.model.User> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        String nomBdd = response.body().getNom();
                        String prenomBdd = response.body().getPrenom();

                        if (prenomBdd != null && nomBdd != null && !prenomBdd.isEmpty() && !nomBdd.isEmpty()) {
                            String prenomFormate = prenomBdd.substring(0, 1).toUpperCase() + prenomBdd.substring(1);
                            String affichage = prenomFormate + " " + nomBdd.toUpperCase();
                            tvUsername.setText(affichage);
                        }
                    }
                }

                @Override
                public void onFailure(retrofit2.Call<com.example.projetperso.model.User> call, Throwable t) {
                    tvUsername.setText("Bonjour " + prefs.getString("USER_PRENOM", "Utilisateur"));                }
            });
        } else {
            tvUsername.setText("Bonjour " + prefs.getString("USER_PRENOM", "Utilisateur"));
        }

        // =======================================================
        // 2. CONFIGURATION DU RECYCLERVIEW
        // =======================================================
        OffreAdapter adapter = new OffreAdapter();
        RecyclerView rv = findViewById(R.id.rvOffres);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        adapter.setListener(p -> {
            Intent i = new Intent(this, OffreDetailActivity.class);
            i.putExtra("offre_id", p.getId());
            startActivity(i);
        });

        // =======================================================
        // 3. BARRE DE NAVIGATION MAISON
        // =======================================================
        View navBar = findViewById(R.id.include_nav_bar);
        LinearLayout btnAccueil = navBar.findViewById(R.id.btn_nav_accueil);
        LinearLayout btnRechercher = navBar.findViewById(R.id.btn_nav_rechercher);
        LinearLayout btnCandidatures = navBar.findViewById(R.id.btn_nav_candidatures);
        LinearLayout btnEntreprise = navBar.findViewById(R.id.btn_nav_entreprise);
        LinearLayout btnProfil = navBar.findViewById(R.id.btn_nav_profil);

        btnAccueil.setOnClickListener(v -> rv.smoothScrollToPosition(0));
        btnProfil.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ProfilActivity.class);
            startActivity(intent);
        });
        // Ajoute tes toasts ou redirections sur les autres boutons si nécessaire...

        // =======================================================
        // 4. APPEL API OFFRES
        // =======================================================
        ApiClient.getApi().getOffres().enqueue(new retrofit2.Callback<HydraCollection<Offre>>() {
            @Override
            public void onResponse(retrofit2.Call<HydraCollection<Offre>> c, retrofit2.Response<HydraCollection<Offre>> r) {
                if (r.isSuccessful() && r.body() != null) {
                    adapter.setItems(r.body().getMember());
                }
            }

            @Override
            public void onFailure(retrofit2.Call<HydraCollection<Offre>> c, Throwable t) {
                Toast.makeText(MainActivity.this, "Erreur de chargement des offres", Toast.LENGTH_SHORT).show();
            }
        });
    }
}