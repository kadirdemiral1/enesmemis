package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// 1. Doğru DTO'yu import et
import com.example.myapplication.models.AdressDTO;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.JsonElement;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory; // 2. GsonConverter'ı import et

public class MainActivity extends AppCompatActivity {

    private LinearLayout listContainer;
    private ArrayList<AdressDTO> veriListesi;
    private AddressApiService apiService;
//    private static final String BASE_URL = "http://148.230.104.195";
    private static final String BASE_URL = "http://148.230.104.195";

    private ActivityResultLauncher<Intent> detailLauncher;
    private final Gson gson = new Gson();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // (EdgeToEdge/Insets kodları - dokunmana gerek yok)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            v.setPadding(insets.getInsets(WindowInsetsCompat.Type.systemBars()).left,
                    insets.getInsets(WindowInsetsCompat.Type.systemBars()).top,
                    insets.getInsets(WindowInsetsCompat.Type.systemBars()).right,
                    insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom);
            return insets;
        });

        listContainer = findViewById(R.id.list_container);
        veriListesi = new ArrayList<>();

        // 3. Retrofit kurulumu (GsonConverterFactory EKLEDİM)
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create()) // ❗️ BU SATIR KRİTİK
                .build();

        apiService = retrofit.create(AddressApiService.class);

        // 4. Verileri çek
        getAllAddress();
        detailLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    // DetailActivity'den "işlem tamam" (silme/güncelleme) sonucu geldiyse
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Toast.makeText(this, "Liste yenileniyor...", Toast.LENGTH_SHORT).show();
                        getAllAddress(); // Listeyi yeniden çek
                    }
                });

        findViewById(R.id.floatingActionButton2).setOnClickListener(v -> {
            // AddAddressActivity'yi (birazdan oluşturacağız) başlat
            Intent intent = new Intent(MainActivity.this, address_add_activity.class);
            detailLauncher.launch(intent); // 'detailLauncher'ı yeniden kullanıyoruz
        });
    }

    private void getAllAddress() {
        // Callback tipi hala <List<AdressDTO>>
        apiService.getAddresses().enqueue(new Callback<List<AdressDTO>>() {
            @Override
            public void onResponse(Call<List<AdressDTO>> call, Response<List<AdressDTO>> response) {
                if (response.isSuccessful() && response.body() != null) {

                    List<AdressDTO> adresListesi = response.body();
                    veriListesi.clear();

                    for (AdressDTO dto : adresListesi) {
                        if (dto == null) continue;
                        veriListesi.add(dto);

                        // ❗️ YENİ MANTIK:
                        // inputType ve payload'ı alıp "anlamlı" bir string'e çevir
                        String gosterilecekMetin = parsePayload(dto.getinputType(), dto.getPayload());

                        // Sadece null olmayan veriyi listeye ekle
//                        if (gosterilecekMetin != null) {
//                            AdressDTO gm = new AdressDTO();
//                            veriListesi.add();
//                        }
                    }

                    listele();
                    Toast.makeText(MainActivity.this, "Veriler çekildi: " + veriListesi.size(), Toast.LENGTH_SHORT).show();

                } else {
                    Log.e("API_GET", "Veri çekme hatası: " + response.code());
                    Toast.makeText(MainActivity.this, "Veri çekme hatası: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<List<AdressDTO>> call, Throwable t) {
                Log.e("API_GET", "Bağlantı Hatası: " + t.getMessage(), t);
                Toast.makeText(MainActivity.this, "Sunucuya ulaşılamadı.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private String parsePayload(String inputType, JsonElement payload) {
        // Önce null kontrolleri
        if (inputType == null || payload == null || payload.isJsonNull()) {
            return null; // Veya "Geçersiz veri"
        }

        try {
            // 'inputType' değerine göre 'payload'u farklı şekillerde işle
            switch (inputType) {
                case "FREEFORM":
                    // payload'u Obje olarak al, içinden "free_text"i çek
                    return payload.getAsJsonObject().get("free_text").getAsString();

                case "STRUCTURED":
                    // payload'u Obje olarak al, içindeki alanları birleştir
                    String city = payload.getAsJsonObject().get("city").getAsString();
                    String street = payload.getAsJsonObject().get("street").getAsString();
                    // (Diğer alanları da ekleyebilirsin: neighborhood, district vb.)
                    return city + ", " + street;

                case "MAP":
                    // payload'u Obje olarak al, lat/lng'yi birleştir
                    String lat = payload.getAsJsonObject().get("lat").getAsString();
                    String lng = payload.getAsJsonObject().get("lng").getAsString();
                    return "Konum: " + lat + ", " + lng;

                case "string":
                case "strings": // "strings" tipini de kapsa
                    // payload'un zaten String olduğunu biliyoruz, doğrudan al
                    return payload.getAsString();

                default:
                    Log.w("parsePayload", "Bilinmeyen inputType: " + inputType);
                    return "Bilinmeyen veri tipi";
            }
        } catch (Exception e) {
            // (JSON parse ederken hata olursa (örn: beklenen alan 'city' gelmezse)
            Log.e("parsePayload", "JSON parse hatası: " + e.getMessage());
            return "Hatalı veri";
        }
    }

    // MainActivity.java içinde...

    private void listele() {
        listContainer.removeAllViews();

        // 1. Listenin adını 'adresListesi' olarak güncelle
        if (veriListesi.isEmpty()) {
            TextView emptyView = new TextView(this);
            emptyView.setText("Gösterilecek veri bulunamadı.");
            emptyView.setTextSize(16);
            listContainer.addView(emptyView);
            return;
        }

        // 2. Döngüyü 'String' yerine 'AdressDTO' ile yap
        for (AdressDTO dto : veriListesi) {

            // 3. Gerekli verileri DTO'dan çek
            String inputType = dto.getinputType();

            // 4. Payload'u parse et (bir önceki cevaptaki parsePayload metodunu kullanır)
            String payloadData = parsePayload(inputType, dto.getPayload());

            // 5. Verileri birleştir (Null kontrolleri ile)
            String inputTypeBaslik = (inputType != null) ? inputType : "Bilinmeyen Tip";
            String payloadIcerik = (payloadData != null) ? payloadData : "Veri yok";

            // 6. Tek bir string oluştur: "INPUT_TYPE: Payload verisi"
            String gosterilecekMetin = inputTypeBaslik + ": " + payloadIcerik;

            // 7. TextView'i oluştur ve ekle
            TextView textView = new TextView(this);
            textView.setText(gosterilecekMetin); // Tek satırda birleşik veriyi göster
            textView.setTextSize(18);
            textView.setPadding(0, 8, 0, 8);

            // ✅ GÜNCELLENEN TIKLAMA OLAYI
            textView.setOnClickListener(v -> {
                // 1. Yeni aktivite için Intent oluştur
                Intent intent = new Intent(MainActivity.this, activity_details.class);

                // 2. Tıklanan DTO'yu JSON string'ine çevir
                String dtoJsonString = gson.toJson(dto);

                // 3. Veriyi Intent'e ekle
                intent.putExtra("EXTRA_ADRES_JSON", dtoJsonString);

                // 4. Aktiviteyi 'startActivity' ile değil, 'launcher' ile başlat
                detailLauncher.launch(intent);
            });

            listContainer.addView(textView);
        }
    }
}