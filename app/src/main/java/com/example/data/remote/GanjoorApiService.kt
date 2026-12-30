package com.example.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface GanjoorApiService {

    @GET("api/ganjoor/poets")
    suspend fun getPoets(): List<GanjoorPoetDto>

    @GET("api/ganjoor/poet/{id}")
    suspend fun getPoetById(@Path("id") id: Int): GanjoorPoetCompleteDto

    @GET("api/ganjoor/cat/{id}")
    suspend fun getCategoryById(
        @Path("id") id: Int,
        @Query("poems") poems: Boolean = true
    ): GanjoorPoetCompleteDto

    @GET("api/ganjoor/poem/{id}")
    suspend fun getPoemById(
        @Path("id") id: Int,
        @Query("catInfo") catInfo: Boolean = true,
        @Query("catPoems") catPoems: Boolean = false,
        @Query("rhymes") rhymes: Boolean = true,
        @Query("recitations") recitations: Boolean = true,
        @Query("comments") comments: Boolean = true,
        @Query("navigation") navigation: Boolean = true
    ): GanjoorPoemCompleteDto

    @GET("api/ganjoor/poem/{id}/comments")
    suspend fun getPoemComments(@Path("id") id: Int): List<GanjoorCommentDto>

    @GET("api/ganjoor/hafez/faal")
    suspend fun getHafezFaal(): GanjoorPoemCompleteDto

    @GET("api/ganjoor/poem/random")
    suspend fun getRandomPoem(@Query("poetId") poetId: Int = 0): GanjoorPoemCompleteDto

    @GET("api/ganjoor/poems/search")
    suspend fun searchPoems(
        @Query("term") term: String,
        @Query("poetId") poetId: Int = 0,
        @Query("catId") catId: Int = 0,
        @Query("PageNumber") pageNumber: Int = 1,
        @Query("PageSize") pageSize: Int = 25
    ): List<GanjoorPoemCompleteDto>

    @GET("api/ganjoor/poems/similar")
    suspend fun getSimilarPoems(
        @Query("metre") metre: String,
        @Query("rhyme") rhyme: String,
        @Query("PageNumber") pageNumber: Int = 1,
        @Query("PageSize") pageSize: Int = 15
    ): List<GanjoorPoemCompleteDto>
}
