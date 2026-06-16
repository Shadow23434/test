package com.ai.note.taker.voice.recorder.master.utils

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class AppDispatcher(val transDispatcher: DispatcherType)

enum class DispatcherType {
  Default,
  IO,
  Main,
  MainIntermediate,
}

@Suppress("unused")
@Module
@InstallIn(SingletonComponent::class)
object DispatchersModule {
  @Provides
  @AppDispatcher(DispatcherType.IO)
  fun providesIODispatcher(): CoroutineDispatcher = Dispatchers.IO

  @Provides
  @AppDispatcher(DispatcherType.Default)
  fun providesDefaultDispatcher(): CoroutineDispatcher = Dispatchers.Default

  @Provides
  @AppDispatcher(DispatcherType.Main)
  fun providesMainDispatcher(): CoroutineDispatcher = Dispatchers.Main

  @Provides
  @AppDispatcher(DispatcherType.MainIntermediate)
  fun providesMainIntermediateDispatcher(): CoroutineDispatcher = Dispatchers.Main.immediate
}
