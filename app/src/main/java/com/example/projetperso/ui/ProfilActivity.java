package com.example.projetperso.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.projetperso.MainActivity;
import com.example.projetperso.R;
import com.example.projetperso.api.ApiClient;
import com.example.projetperso.model.User;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfilActivity extends AppCompatActivity {
    private User utilisateurCourant;
    private EditText etNom, etPrenom, etEmail;
    private Button btnModifier, btnLogout, btnSupprimer;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil);

        // 1. Liaison UI
        etPrenom = findViewById(R.id.et_profil_prenom);
        etNom = findViewById(R.id.et_profil_nom);
        etEmail = findViewById(R.id.et_profil_email);

        btnModifier = findViewById(R.id.btn_profil_modifier);
        btnLogout = findViewById(R.id.btn_profil_logout);
        btnSupprimer = findViewById(R.id.btn_profil_supprimer);

        // Récupération de l'ID de l'utilisateur connecté
        SharedPreferences prefs = getSharedPreferences("APP_PREFS", Context.MODE_PRIVATE);
        userId = prefs.getInt("USER_ID", -1);

        if (userId == -1) {
            Toast.makeText(this, "Erreur : Session expirée", Toast.LENGTH_SHORT).show();
            redirectionLogin();
            return;
        }

        // 2. PRÉ-REMPLISSAGE DES INFOS (GET)
        chargerDonneesUtilisateur();

        // =======================================================
        // 3. BOUTON ENREGISTRER (PUT) - VERSION CORRIGÉE
        // =======================================================
        btnModifier.setOnClickListener(v -> {
            String nouveauNom = etNom.getText().toString().trim();
            String nouveauPrenom = etPrenom.getText().toString().trim();
            String nouvelEmail = etEmail.getText().toString().trim();

            if(nouveauNom.isEmpty() || nouveauPrenom.isEmpty() || nouvelEmail.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            if (utilisateurCourant != null) {
                // On applique les changements sur l'objet complet récupéré au démarrage
                utilisateurCourant.setNom(nouveauNom);
                utilisateurCourant.setPrenom(nouveauPrenom);
                utilisateurCourant.setEmail(nouvelEmail);

                // On envoie cet objet complet au PUT
                ApiClient.getApi().updateUser(userId, utilisateurCourant).enqueue(new Callback<User>() {
                    @Override
                    public void onResponse(Call<User> call, Response<User> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(ProfilActivity.this, "Informations mises à jour avec succès !", Toast.LENGTH_SHORT).show();
                        } else {
                            // On affiche le code d'erreur de Symfony (ex: 400 ou 422) pour savoir exactement ce qui coince
                            Toast.makeText(ProfilActivity.this, "Erreur " + response.code() + " de Symfony", Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<User> call, Throwable t) {
                        Toast.makeText(ProfilActivity.this, "Erreur réseau", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        // 4. BOUTON SUPPRIMER LE COMPTE (DELETE)
        btnSupprimer.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Supprimer le compte")
                    .setMessage("Êtes-vous sûr de vouloir supprimer votre compte définitivement ? Cette action est irréversible.")
                    .setPositiveButton("Oui, supprimer", (dialog, which) -> {

                        // Appel API DELETE
                        ApiClient.getApi().deleteUser(userId).enqueue(new Callback<Void>() {
                            @Override
                            public void onResponse(Call<Void> call, Response<Void> response) {
                                if (response.isSuccessful()) {
                                    Toast.makeText(ProfilActivity.this, "Compte supprimé définitivement.", Toast.LENGTH_LONG).show();
                                    // Nettoyage des préférences locales
                                    prefs.edit().clear().apply();
                                    redirectionLogin();
                                } else {
                                    Toast.makeText(ProfilActivity.this, "Erreur de suppression", Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<Void> call, Throwable t) {
                                Toast.makeText(ProfilActivity.this, "Erreur réseau", Toast.LENGTH_SHORT).show();
                            }
                        });
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
        });

        // 5. BOUTON DÉCONNEXION
        btnLogout.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            Toast.makeText(this, "Déconnexion réussie", Toast.LENGTH_SHORT).show();
            redirectionLogin();
        });

        // 6. GESTION DE LA NAV BARRE INCLUSE
        View navBar = findViewById(R.id.include_nav_bar);
        LinearLayout btnAccueil = navBar.findViewById(R.id.btn_nav_accueil);
        LinearLayout btnProfil = navBar.findViewById(R.id.btn_nav_profil);

        btnAccueil.setOnClickListener(v -> {
            Intent intent = new Intent(ProfilActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        btnProfil.setOnClickListener(v -> Toast.makeText(this, "Vous êtes déjà sur votre profil", Toast.LENGTH_SHORT).show());
    }

    private void chargerDonneesUtilisateur() {
        ApiClient.getApi().getUserById(userId).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // On garde l'objet complet envoyé par Symfony (avec ses rôles, son password, etc.)
                    utilisateurCourant = response.body();

                    etNom.setText(utilisateurCourant.getNom());
                    etPrenom.setText(utilisateurCourant.getPrenom());
                    etEmail.setText(utilisateurCourant.getEmail());
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(ProfilActivity.this, "Impossible de charger vos informations", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void redirectionLogin() {
        Intent intent = new Intent(ProfilActivity.this, authentification.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}