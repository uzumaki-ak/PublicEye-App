package com.vouch.app.core.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.createSupabaseClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SupabaseModule {

    @Provides
    @Singleton
    fun provideSupabaseClient(): SupabaseClient = createSupabaseClient(
        supabaseUrl = "https://cjqutqfhkeubnjozslxn.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImNqcXV0cWZoa2V1Ym5qb3pzbHhuIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzE0MDUyMDIsImV4cCI6MjA4Njk4MTIwMn0.0mOJaOIM5HNKQhd2KKMJfsc-tqZs_mPQRi2m7htjCsM"
    ) {
        install(Auth)
    }

    @Provides
    @Singleton
    fun provideAuth(client: SupabaseClient): Auth = client.auth
}
