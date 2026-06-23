package com.example.projetperso.api;

import com.example.projetperso.model.Candidature;
import com.example.projetperso.model.HydraCollection;
import com.example.projetperso.model.LoginRequest;
import com.example.projetperso.model.LoginResponse;
import com.example.projetperso.model.Offre;
import com.example.projetperso.model.User;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {

@GET("api/offres")
    Call<HydraCollection<Offre>> getOffres();
@GET("api/offres/{id}")
Call<Offre> getOffreById(@Path("id") int id);

@POST("/api/login_check")
Call<LoginResponse> login(@Body LoginRequest request);

@GET("api/users/{id}")
Call<User> getUserById(@Path("id") int id);
@Headers("Content-Type: application/ld+json")
@POST("api/candidatures")
Call<Candidature> postCandidature(@Body Candidature candidature);

// Dans ApiService.java
// 1. Pour modifier les informations (Prénom, Nom, Email)

@Headers("Content-Type: application/json") // Ou "application/ld+json" selon la config de ton API
@PUT("api/users/{id}")
Call<User> updateUser(@Path("id") int id, @Body User user);

// 2. Pour supprimer définitivement le compte
@DELETE("api/users/{id}")
Call<Void> deleteUser(@Path("id") int id);

@GET("api/users")
Call<HydraCollection<User>> getUsers();
}