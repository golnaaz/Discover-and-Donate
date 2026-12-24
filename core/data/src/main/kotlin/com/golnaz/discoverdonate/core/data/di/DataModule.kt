package com.golnaz.discoverdonate.core.data.di

import com.golnaz.discoverdonate.core.data.api.CampaignDataSource
import com.golnaz.discoverdonate.core.data.api.CampaignDataSourceImpl
import com.golnaz.discoverdonate.core.data.repository.CampaignRepositoryImpl
import com.golnaz.discoverdonate.core.domain.repository.CampaignRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    abstract fun bindRemoteDataSource(impl: CampaignDataSourceImpl): CampaignDataSource

    @Binds
    abstract fun bindCampaignRepository(impl: CampaignRepositoryImpl): CampaignRepository
}