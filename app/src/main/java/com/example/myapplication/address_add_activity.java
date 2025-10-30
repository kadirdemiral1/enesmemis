package com.example.myapplication;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.models.AdressDTO;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive; // ❗️BUNU IMPORT ET

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class address_add_activity extends AppCompatActivity {

    private EditText editTextAddPayload;
    private Button buttonSave;

    private AddressApiService apiService;
    private final Gson gson = new Gson();

    // ❗️ Port numarasını 'activity_details' ile aynı yaptığından emin ol
    private static final String BASE_URL = "http://148.230.104.195"; // ❗️ Örnek port

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_address_add);

        editTextAddPayload = findViewById(R.id.editTextAddPayload);
        buttonSave = findViewById(R.id.buttonSave);

        setupRetrofit();
        buttonSave.setOnClickListener(v -> createAddress());
    }

    private void setupRetrofit() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(AddressApiService.class);
    }

    // =================================================================
    // ✅ YENİ 'createAddress' METODU (Swagger Örneğine Göre)
    // =================================================================
    private void createAddress() {
        String payloadText = editTextAddPayload.getText().toString();
        if (payloadText.isEmpty()) {
            Toast.makeText(this, "Adres metni boş olamaz", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1. Yeni DTO objesini oluştur
        AdressDTO newDto = new AdressDTO();

        // ❗️ DTO'na 'setInputType' metodunu (Adım 1'deki gibi) eklediğinden emin ol

        // 2. 'inputType'ı ayarla (Swagger'a göre "string")
        newDto.setInputType("string");

        // 3. 'payload'u ayarla (Swagger'a göre düz string)
        newDto.setPayload(new JsonPrimitive(payloadText));

        Log.d("API_CREATE", "Gönderilen JSON: " + gson.toJson(newDto)); // API'ye gideni gör

        // 4. API'ye POST isteği at
        apiService.createAddress(newDto).enqueue(new Callback<AdressDTO>() {
            @Override
            public void onResponse(Call<AdressDTO> call, Response<AdressDTO> response) {
                if (response.isSuccessful()) { // 201 Created veya 200 OK
                    Toast.makeText(address_add_activity.this, "Adres başarıyla eklendi.", Toast.LENGTH_SHORT).show();
                    setResult(Activity.RESULT_OK); // MainActivity'yi yenilemesi için
                    finish(); // Bu aktiviteyi kapat
                } else {
                    String hataMesaji = "Bilinmeyen sunucu hatası";
                    if (response.errorBody() != null) {
                        try {
                            hataMesaji = response.errorBody().string();
                        } catch (IOException e) { e.printStackTrace(); }
                    }
                    Log.e("API_CREATE", "Ekleme hatası Kodu: " + response.code());
                    Log.e("API_CREATE", "Sunucu Mesajı: " + hataMesaji);
                    Toast.makeText(address_add_activity.this, "Ekleme hatası: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AdressDTO> call, Throwable t) {
                Log.e("API_CREATE", "Bağlantı Hatası: " + t.getMessage(), t);
                Toast.makeText(address_add_activity.this, "Ekleme başarısız: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}