package com.example.projetperso.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetperso.MainActivity;
import com.example.projetperso.R;
import com.example.projetperso.api.ApiClient;
import com.example.projetperso.model.HydraCollection;
import com.example.projetperso.model.LoginRequest;
import com.example.projetperso.model.LoginResponse;
import com.example.projetperso.model.User;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class authentification extends AppCompatActivity {
    private EditText etEmail, etPassword;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_authentification);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);

        btnLogin.setOnClickListener(v -> {

            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            LoginRequest request = new LoginRequest(email, password);

            String emailConnecte = email;

            ApiClient.getApi().login(request).enqueue(new Callback<LoginResponse>() {
                @Override
                public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {

                    if (response.isSuccessful() && response.body() != null) {

                        String token = response.body().getToken();
                        String emailConnecte = email.trim().toLowerCase();

                        ApiClient.getApi().getUsers().enqueue(new Callback<HydraCollection<User>>() {
                            @Override
                            public void onResponse(Call<HydraCollection<User>> call,
                                                   Response<HydraCollection<User>> responseUser) {

                                for (User u : responseUser.body().getMember()) {
                                    String emailUser = u.getEmail().trim().toLowerCase();

                                    if (emailConnecte.equals(emailUser)) {
                                        getSharedPreferences("APP_PREFS", MODE_PRIVATE)
                                                .edit()
                                                .putString("TOKEN", token)
                                                .putInt("USER_ID", u.getId())
                                                .putString("USER_PRENOM", u.getPrenom())
                                                .apply();

                                        startActivity(new Intent(authentification.this, MainActivity.class));
                                        finish();
                                        return;
                                    }
                                }

                                Toast.makeText(authentification.this, "Utilisateur introuvable", Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onFailure(Call<HydraCollection<User>> call, Throwable t) {
                                Log.e("LOGIN", "Erreur getUsers", t);
                            }
                        });
                    }
                }

                @Override
                public void onFailure(Call<LoginResponse> call, Throwable t) {
                    Log.e("LOGIN", "Erreur login", t);
                }
            });
        });
    }
}