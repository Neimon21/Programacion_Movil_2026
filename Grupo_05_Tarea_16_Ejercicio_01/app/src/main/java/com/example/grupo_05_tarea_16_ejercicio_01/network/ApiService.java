package com.example.grupo_05_tarea_16_ejercicio_01.network;

import com.example.grupo_05_tarea_16_ejercicio_01.network.dto.LoginRequest;
import com.example.grupo_05_tarea_16_ejercicio_01.network.dto.LoginResponse;
import com.example.grupo_05_tarea_16_ejercicio_01.network.dto.MultimediaUploadResponse;
import com.example.grupo_05_tarea_16_ejercicio_01.network.dto.SyncCatalogoResponse;
import com.example.grupo_05_tarea_16_ejercicio_01.network.dto.SyncViajesRequest;
import com.example.grupo_05_tarea_16_ejercicio_01.network.dto.SyncViajesResponse;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;
import com.example.grupo_05_tarea_16_ejercicio_01.network.dto.SyncConfirmacion;

/**
 * Contrato Retrofit con los 4 endpoints mínimos del WebService definidos en la Tarea 16.
 */
public interface ApiService {

    @POST("api/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @GET("api/sincronizacion")
    Call<SyncCatalogoResponse> obtenerCatalogos();

    @POST("api/sync-viajes")
    Call<SyncViajesResponse> sincronizarViajes(@Body SyncViajesRequest request);

    @GET("api/sync-viajes/equivalencia/{idLocal}")
    Call<SyncConfirmacion> obtenerEquivalenciaViaje(
            @Path("idLocal") int idLocal,
            @Query("dispositivo_id") String dispositivoId
    );

    @Multipart
    @POST("api/multimedia/upload")
    Call<MultimediaUploadResponse> subirMultimedia(
            @Part("CodigoViaje") RequestBody codigoViaje,
            @Part("tipo") RequestBody tipo,
            @Part MultipartBody.Part archivo
    );
}
