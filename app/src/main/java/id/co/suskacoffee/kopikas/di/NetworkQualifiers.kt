package id.co.suskacoffee.kopikas.di

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthOkHttp

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RestOkHttp

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RestRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class StorageRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class PrayerRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class FunctionRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class Demo
