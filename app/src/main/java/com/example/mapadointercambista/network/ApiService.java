package com.example.mapadointercambista.network;

import com.example.mapadointercambista.dto.request.AgenciaUpdateRequestDto;
import com.example.mapadointercambista.dto.request.CreateAgenciaRequestDto;
import com.example.mapadointercambista.dto.request.IntercambistaUpdtRequestDto;
import com.example.mapadointercambista.dto.request.LoginRequestDto;
import com.example.mapadointercambista.dto.request.RegisterUserRequestDto;
import com.example.mapadointercambista.dto.request.RespostaRequestDto;
import com.example.mapadointercambista.dto.response.AgenciaResponseDto;
import com.example.mapadointercambista.dto.response.DestinoResponseDto;
import com.example.mapadointercambista.dto.response.ForumResponseDto;
import com.example.mapadointercambista.dto.response.IntercambistaResponseDto;
import com.example.mapadointercambista.dto.response.LoginResponseDto;
import com.example.mapadointercambista.dto.response.RegisterUserResponseDto;
import com.example.mapadointercambista.dto.response.RespostaResponseDto;

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;

public interface ApiService {

    @POST("auth/login")
    Call<LoginResponseDto> login(@Body LoginRequestDto request);

    @POST("auth/register/intercambista")
    Call<RegisterUserResponseDto> registerIntercambista(@Body RegisterUserRequestDto request);

    @POST("auth/register/agencia")
    Call<AgenciaResponseDto> registerAgencia(@Body CreateAgenciaRequestDto request);

    @Multipart
    @POST("intercambista/{username}/foto")
    Call<IntercambistaResponseDto> uploadFotoPerfil(
            @Path("username") String username,
            @Part MultipartBody.Part image
    );

    @Multipart
    @POST("agencia/{username}/foto")
    Call<AgenciaResponseDto> uploadFotoAgencia(
            @Path("username") String username,
            @Part MultipartBody.Part image
    );

    @GET("pacotes")
    Call<List<DestinoResponseDto>> getPacotes();

    @Multipart
    @POST("pacotes")
    Call<DestinoResponseDto> criarPacote(
            @Part("usernameAgencia") RequestBody usernameAgencia,
            @Part("tipoDuracao") RequestBody tipoDuracao,
            @Part("tipoIntercambio") RequestBody tipoIntercambio,
            @Part("idPais") RequestBody idPais,
            @Part("duracao") RequestBody duracao,
            @Part("preco") RequestBody preco,
            @Part("cidade") RequestBody cidade,
            @Part("universidade") RequestBody universidade,
            @Part("descricao") RequestBody descricao,
            @Part MultipartBody.Part image
    );

    @GET("pacotes/{id}")
    Call<DestinoResponseDto> getPacotePorId(@Path("id") String id);

    @GET("pacotes/agencia/{agenciaUsername}")
    Call<List<DestinoResponseDto>> getPacotesPorAgencia(@Path("agenciaUsername") String agenciaUsername);

    @GET("pacotes/pais/{idPais}")
    Call<List<DestinoResponseDto>> getPacotesPorPais(@Path("idPais") String idPais);

    @GET("pacotes/cidade/{cidade}")
    Call<List<DestinoResponseDto>> getPacotesPorCidade(@Path("cidade") String cidade);

    @GET("intercambista/{username}")
    Call<IntercambistaResponseDto> getIntercambista(@Path("username") String username);
    @GET("foruns")
    Call<List<ForumResponseDto>> listarForuns();

    @GET("foruns/{id}")
    Call<ForumResponseDto> buscarForumPorId(@Path("id") String id);

    @Multipart
    @POST("foruns")
    Call<ForumResponseDto> criarForum(
            @Part("username") RequestBody username,
            @Part("titulo") RequestBody titulo,
            @Part("comentario") RequestBody comentario,
            @Part MultipartBody.Part image
    );

    @PUT("foruns/{id}/like")
    Call<ForumResponseDto> curtirForum(@Path("id") String id);

    @DELETE("foruns/{id}/like")
    Call<ForumResponseDto> removerCurtidaForum(@Path("id") String id);

    @PUT("foruns/{id}/deslike")
    Call<ForumResponseDto> descurtirForum(@Path("id") String id);

    @DELETE("foruns/{id}/deslike")
    Call<ForumResponseDto> removerDescurtidaForum(@Path("id") String id);

    @DELETE("foruns/{id}")
    Call<Void> deletarForum(@Path("id") String id);

    @GET("foruns/{idForum}/respostas")
    Call<List<RespostaResponseDto>> listarRespostasPorForum(@Path("idForum") String idForum);

    @POST("foruns/{idForum}/respostas")
    Call<RespostaResponseDto> criarRespostaForum(
            @Path("idForum") String idForum,
            @Body RespostaRequestDto request
    );

    @PUT("respostas/{id}/like")
    Call<RespostaResponseDto> curtirResposta(@Path("id") String id);

    @PUT("respostas/{id}/deslike")
    Call<RespostaResponseDto> descurtirResposta(@Path("id") String id);

    @DELETE("respostas/{id}")
    Call<Void> deletarResposta(@Path("id") String id);
    @PUT("intercambista")
    Call<IntercambistaResponseDto> updateIntercambista(@Body IntercambistaUpdtRequestDto request);

    @GET("agencia/{username}")
    Call<AgenciaResponseDto> getAgencia(@Path("username") String username);

    @PUT("agencia")
    Call<AgenciaResponseDto> updateAgencia(@Body AgenciaUpdateRequestDto request);

    @DELETE("agencia/{username}")
    Call<Void> deleteAgencia(@Path("username") String username);
}
