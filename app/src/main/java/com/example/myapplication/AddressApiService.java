package com.example.myapplication;

import android.location.Address;

import com.example.myapplication.models.AdressDTO;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface AddressApiService {
    @GET("api/addresses")
    Call<List<AdressDTO>> getAddresses();

    @GET("api/addresses/{id}")
    Call<AdressDTO> getAddressById(@Path("id") int addressesId);

    @POST("api/addresses")
    Call<AdressDTO> createAddress(@Body AdressDTO address);

    @PUT("api/addresses/{id}")
    Call<AdressDTO> updateAddress(@Path("id") int addressesId, @Body AdressDTO address);

    @DELETE("api/addresses/{id}")
    Call<Void> deleteAddress(@Path("id") int addressesId);
}
