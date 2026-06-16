package com.ai.note.core

import com.ai.note.core.dispatcher.AppCoroutineDispatchers
import com.ai.note.core.dispatcher.AppCoroutineScope
import com.ai.note.core.dispatcher.DefaultAppCoroutineDispatchers
import com.ai.note.core.dispatcher.DefaultAppCoroutineScope
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface CoreModule {
  @Binds
  @Singleton
  fun appCoroutineDispatchers(impl: DefaultAppCoroutineDispatchers): AppCoroutineDispatchers

  @Binds
  @Singleton
  fun appCoroutineScope(impl: DefaultAppCoroutineScope): AppCoroutineScope
}
