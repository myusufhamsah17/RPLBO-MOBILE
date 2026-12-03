package id.co.suskacoffee.kopikas.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import id.co.suskacoffee.kopikas.data.repository.*
import id.co.suskacoffee.kopikas.domain.repository.*
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DemoModule {

    @Binds
    @Singleton
    @Demo
    abstract fun bindDemoAuthRepository(
        impl: DemoAuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    @Demo
    abstract fun bindDemoProductRepository(
        impl: DemoProductRepositoryImpl
    ): ProductRepository

    @Binds
    @Singleton
    @Demo
    abstract fun bindDemoOrderRepository(
        impl: DemoOrderRepositoryImpl
    ): OrderRepository

    @Binds
    @Singleton
    @Demo
    abstract fun bindDemoCashClosingRepository(
        impl: DemoCashClosingRepositoryImpl
    ): CashClosingRepository
}
