package com.ai.note.data.di

import com.ai.note.data.datasource.local.EmployeeLocalDataSource
import com.ai.note.data.datasource.local.EmployeeLocalDataSourceImpl
import com.ai.note.data.datasource.local.FavoriteLocalDataSource
import com.ai.note.data.datasource.local.FavoriteLocalDataSourceImpl
import com.ai.note.data.datasource.remote.AuthRemoteDataSource
import com.ai.note.data.datasource.remote.AuthRemoteDataSourceImpl
import com.ai.note.data.datasource.remote.EmployeeRemoteDataSource
import com.ai.note.data.datasource.remote.EmployeeRemoteDataSourceImpl
import com.ai.note.data.datasource.remote.MeetingRemoteDataSource
import com.ai.note.data.datasource.remote.MeetingRemoteDataSourceImpl
import com.ai.note.data.datasource.remote.PetRemoteDataSource
import com.ai.note.data.datasource.remote.PetRemoteDataSourceImpl
import com.ai.note.data.datasource.remote.TaskRemoteDataSource
import com.ai.note.data.datasource.remote.TaskRemoteDataSourceImpl
import com.ai.note.data.datasource.remote.UserRemoteDataSource
import com.ai.note.data.datasource.remote.UserRemoteDataSourceImpl
import com.ai.note.data.mapper.either.LocalErrorMapper
import com.ai.note.data.mapper.either.LocalErrorMapperImpl
import com.ai.note.data.mapper.either.RemoteErrorMapper
import com.ai.note.data.mapper.either.RemoteErrorMapperImpl
import com.ai.note.data.repository.AuthRepositoryImpl
import com.ai.note.data.repository.EmployeeRepositoryImpl
import com.ai.note.data.repository.FavoriteRepositoryImpl
import com.ai.note.data.repository.HomeRepositoryImpl
import com.ai.note.data.repository.LocalPreferencesRepositoryImpl
import com.ai.note.data.repository.MeetingRepositoryImpl
import com.ai.note.data.repository.TaskRepositoryImpl
import com.ai.note.data.repository.UserRepositoryImpl
import com.ai.note.data.utils.ConnectivityManagerNetworkMonitor
import com.ai.note.data.utils.NetworkMonitor
import com.ai.note.domain.repository.AuthRepository
import com.ai.note.domain.repository.EmployeeRepository
import com.ai.note.domain.repository.FavoriteRepository
import com.ai.note.domain.repository.HomeRepository
import com.ai.note.domain.repository.LocalPreferencesRepository
import com.ai.note.domain.repository.MeetingRepository
import com.ai.note.domain.repository.TaskRepository
import com.ai.note.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface DataModule {
  // ------------------- Binds DataSources -------------------
  @Binds
  fun authRemoteDataSource(impl: AuthRemoteDataSourceImpl): AuthRemoteDataSource

  @Binds
  fun employeeRemoteDataSource(impl: EmployeeRemoteDataSourceImpl): EmployeeRemoteDataSource

  @Binds
  fun employeeLocalDataSource(impl: EmployeeLocalDataSourceImpl): EmployeeLocalDataSource

  @Binds
  fun meetingRemoteDataSource(impl: MeetingRemoteDataSourceImpl): MeetingRemoteDataSource

  @Binds
  fun petRemoteDataSource(impl: PetRemoteDataSourceImpl): PetRemoteDataSource

  @Binds
  fun petFavoriteDataSource(impl: FavoriteLocalDataSourceImpl): FavoriteLocalDataSource

  @Binds
  fun taskRemoteDataSource(impl: TaskRemoteDataSourceImpl): TaskRemoteDataSource

  @Binds
  fun userRemoteDataSource(impl: UserRemoteDataSourceImpl): UserRemoteDataSource

  // ------------------- Binds Repositories -------------------
  @Binds
  @Singleton
  fun bindAuthRepository(authRepositoryImpl: AuthRepositoryImpl): AuthRepository

  @Binds
  @Singleton
  fun bindEmployeeRepository(employeeRepositoryImpl: EmployeeRepositoryImpl): EmployeeRepository

  @Binds
  @Singleton
  fun bindMeetingRepository(meetingRepositoryImpl: MeetingRepositoryImpl): MeetingRepository

  @Binds
  @Singleton
  fun bindHomeRepository(homeRepositoryImpl: HomeRepositoryImpl): HomeRepository

  @Binds
  @Singleton
  fun favoriteRepository(favoriteRepository: FavoriteRepositoryImpl): FavoriteRepository

  @Binds
  @Singleton
  fun localPreferenceRepository(localPreferenceRepository: LocalPreferencesRepositoryImpl): LocalPreferencesRepository

  @Binds
  @Singleton
  fun bindTaskRepository(taskRepositoryImpl: TaskRepositoryImpl): TaskRepository

  @Binds
  @Singleton
  fun bindUserRepository(userRepositoryImpl: UserRepositoryImpl): UserRepository

  // ------------------- Binds Utils -------------------
  @Binds
  @Singleton
  fun localErrorMapper(implLocal: LocalErrorMapperImpl): LocalErrorMapper

  @Binds
  @Singleton
  fun remoteErrorMapper(implRemote: RemoteErrorMapperImpl): RemoteErrorMapper

  @Binds
  @Singleton
  fun bindNetworkMonitor(networkMonitor: ConnectivityManagerNetworkMonitor): NetworkMonitor
}
