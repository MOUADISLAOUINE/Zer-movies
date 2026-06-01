package com.streamvault.di

import com.streamvault.data.api.RetrofitClient
import com.streamvault.data.api.VidApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideVidApiService(): VidApiService {
        return RetrofitClient.vidApiService
    }
}
