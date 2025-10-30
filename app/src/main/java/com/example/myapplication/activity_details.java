package com.example.myapplication;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.models.AdressDTO;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.io.IOException; // ❗️ Hata loglaması için eklendi

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

// (Sınıf adını 'activity_details' olarak bıraktım, 'DetailActivity' daha standarttır)
public class activity_details extends AppCompatActivity {

    private TextView textViewDetailInputType;
    private EditText editTextDetailPayload;
    private Button buttonUpdate, buttonDelete;

    private AddressApiService apiService;
    private AdressDTO currentAdres;
    private final Gson gson = new Gson();

    // ✅ 1. DÜZELTME: LÜTFEN BURAYA API'NİN ÇALIŞTIĞI PORTU YAZ
    // (Örnek olarak 5109 kullandım)
    private static final String BASE_URL = "http://148.230.104.195";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        textViewDetailInputType = findViewById(R.id.textViewDetailInputType);
        editTextDetailPayload = findViewById(R.id.editTextDetailPayload);
        buttonUpdate = findViewById(R.id.buttonUpdate);
        buttonDelete = findViewById(R.id.buttonDelete);

        setupRetrofit();

        String dtoJsonString = getIntent().getStringExtra("EXTRA_ADRES_JSON");
        if (dtoJsonString == null) {
            Toast.makeText(this, "Veri yüklenemedi.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        this.currentAdres = gson.fromJson(dtoJsonString, AdressDTO.class);
        if (currentAdres == null) {
            Toast.makeText(this, "Veri parse edilemedi.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        displayData();
        buttonDelete.setOnClickListener(v -> deleteAddress());
        buttonUpdate.setOnClickListener(v -> updateAddress());
    }

    private void setupRetrofit() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(AddressApiService.class);
    }

    private void displayData() {
        textViewDetailInputType.setText(currentAdres.getinputType());
        String payloadString = parsePayload(currentAdres.getinputType(), currentAdres.getPayload());
        editTextDetailPayload.setText(payloadString);
    }

    // =================================================================
    // SİLME METODU (Hata Loglaması Düzeltildi)
    // =================================================================
    private void deleteAddress() {
        if (currentAdres == null) return;

        // ❗️ KONTROL: Gönderdiğin ID'yi Logcat'ten kontrol et (0 olmadığından emin ol)
        Log.d("API_DELETE", "Siliniyor: ID " + currentAdres.getId());

        apiService.deleteAddress(currentAdres.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) { // 204 No Content
                    Toast.makeText(activity_details.this, "Adres silindi.", Toast.LENGTH_SHORT).show();
                    setResult(Activity.RESULT_OK);
                    finish();
                } else {
                    // ✅ 2. DÜZELTME: Sunucudan gelen 500 hatasının detayını GÖRMEK
                    String hataMesaji = "Bilinmeyen sunucu hatası";
                    if (response.errorBody() != null) {
                        try {
                            hataMesaji = response.errorBody().string(); // Sunucunun yolladığı C# hatası
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }
                    Log.e("API_DELETE", "Silme hatası Kodu: " + response.code());
                    Log.e("API_DELETE", "Sunucu Mesajı: " + hataMesaji); // Gerçek hata burada
                    Toast.makeText(activity_details.this, "Silme hatası: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e("API_DELETE", "Bağlantı Hatası: " + t.getMessage(), t);
                Toast.makeText(activity_details.this, "Silme başarısız: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // =================================================================
    // GÜNCELLEME METODU (İsteğine Göre Yeniden Yazıldı)
    // =================================================================
    private void updateAddress() {
        if (currentAdres == null) return;

        String inputType = currentAdres.getinputType();
        String yeniPayloadVerisi = editTextDetailPayload.getText().toString();
        JsonElement yeniJsonPayload;

        try {
            // ✅ 3. DÜZELTME: İsteğine göre standart güncelleme mantığı
            switch (inputType) {
                case "string":
                case "strings":
                    // Tip 'string' ise, payload düz metindir (JsonPrimitive)
                    yeniJsonPayload = new JsonPrimitive(yeniPayloadVerisi);
                    break;

                case "FREEFORM":
                case "STRUCTURED": // Bu tipi de artık GÜNCELLİYORUZ
                case "MAP":        // Bu tipi de artık GÜNCELLİYORUZ
                default:
                    // Diğer tüm tipler ('Obje' olanlar) için standart tek anahtarlı
                    // bir JSON objesi oluştur: {"free_text": "yeni veri"}
                    JsonObject standartObje = new JsonObject();
                    standartObje.addProperty("free_text", yeniPayloadVerisi);
                    yeniJsonPayload = standartObje;
                    break;
            }

        } catch (Exception e) {
            Log.e("API_UPDATE", "JSON oluşturma hatası: " + e.getMessage());
            Toast.makeText(this, "Payload oluşturulamadı.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1. 'currentAdres' objemizi yeni payload ile güncelle
        currentAdres.setPayload(yeniJsonPayload);

        Log.d("API_UPDATE", "Güncelleniyor: ID " + currentAdres.getId());
        Log.d("API_UPDATE", "Gönderilen JSON: " + gson.toJson(currentAdres)); // API'ye gideni gör

        // 2. API'ye güncelleme isteği at
        apiService.updateAddress(currentAdres.getId(), currentAdres).enqueue(new Callback<AdressDTO>() {
            @Override
            public void onResponse(Call<AdressDTO> call, Response<AdressDTO> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(activity_details.this, "Başarıyla güncellendi.", Toast.LENGTH_SHORT).show();
                    setResult(Activity.RESULT_OK);
                    finish();
                } else {
                    // Güncelleme hatasını da detaylı logla
                    String hataMesaji = "Bilinmeyen sunucu hatası";
                    if (response.errorBody() != null) {
                        try {
                            hataMesaji = response.errorBody().string();
                        } catch (IOException e) { e.printStackTrace(); }
                    }
                    Log.e("API_UPDATE", "Güncelleme hatası Kodu: " + response.code());
                    Log.e("API_UPDATE", "Sunucu Mesajı: " + hataMesaji);
                    Toast.makeText(activity_details.this, "Güncelleme hatası: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AdressDTO> call, Throwable t) {
                Log.e("API_UPDATE", "Bağlantı Hatası: " + t.getMessage(), t);
                Toast.makeText(activity_details.this, "Güncelleme başarısız: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // =================================================================
    // PAYLOAD PARSE METODU (Dokunmadım)
    // =================================================================
    private String parsePayload(String inputType, JsonElement payload) {
        if (inputType == null || payload == null || payload.isJsonNull()) {
            return null;
        }
        try {
            switch (inputType) {
                case "FREEFORM":
                    return payload.getAsJsonObject().get("free_text").getAsString();
                case "STRUCTURED":
                    String city = payload.getAsJsonObject().get("city").getAsString();
                    String street = payload.getAsJsonObject().get("street").getAsString();
                    return city + ", " + street;
                case "MAP":
                    String lat = payload.getAsJsonObject().get("lat").getAsString();
                    String lng = payload.getAsJsonObject().get("lng").getAsString();
                    return "Konum: " + lat + ", " + lng;
                case "string":
                case "strings":
                    return payload.getAsString();
                default:
                    Log.w("parsePayload", "Bilinmeyen tip: " + inputType);
                    return "Bilinmeyen veri tipi";
            }
        } catch (Exception e) {
            Log.e("parsePayload", "JSON parse hatası: " + e.getMessage());
            return "Hatalı veri";
        }
    }
}