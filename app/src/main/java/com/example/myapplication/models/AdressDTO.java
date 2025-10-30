package com.example.myapplication.models;

import com.google.gson.JsonElement; // ❗️ BURAYI IMPORT ET
import com.google.gson.annotations.SerializedName;

public class AdressDTO {

    @SerializedName("id")
    private int id;

    @SerializedName("inputType")
    private String inputType;

    // ❗️ KRİTİK DEĞİŞİKLİK:
    // Tipi 'String' veya 'PayloadDTO' değil, 'JsonElement' yap
    @SerializedName("payload")
    private JsonElement payload;

    // --- Getter'lar ---

    public int getId() {
        return id;
    }

    public String getinputType() {
        return inputType;
    }

    // Getter'ı da güncelle
    public JsonElement getPayload() {
        return payload;
    }

    public void setPayload(JsonElement payload) {
        this.payload = payload;
    }

    public void setInputType(String inputType) {
        this.inputType = inputType;
    }
}