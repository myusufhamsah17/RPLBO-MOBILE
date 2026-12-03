package id.co.suskacoffee.kopikas.di

import id.co.suskacoffee.kopikas.data.repository.AuthRepositoryImpl
import id.co.suskacoffee.kopikas.data.repository.CashClosingRepositoryImpl
import id.co.suskacoffee.kopikas.data.repository.ProductRepositoryImpl
import id.co.suskacoffee.kopikas.data.repository.OrderRepositoryImpl
import id.co.suskacoffee.kopikas.domain.repository.AuthRepository
import id.co.suskacoffee.kopikas.domain.repository.CashClosingRepository
import id.co.suskacoffee.kopikas.domain.repository.ProductRepository
import id.co.suskacoffee.kopikas.domain.repository.OrderRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindProductRepository(
        productRepositoryImpl: ProductRepositoryImpl
    ): ProductRepository

    @Binds
    @Singleton
    abstract fun bindOrderRepository(
        orderRepositoryImpl: OrderRepositoryImpl
    ): OrderRepository

    @Binds
    @Singleton
    abstract fun bindCashClosingRepository(
        cashClosingRepositoryImpl: CashClosingRepositoryImpl
    ): CashClosingRepository
}
