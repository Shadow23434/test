package com.ai.note.data.datasource.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.dataStoreFile
import com.ai.note.core.dispatcher.AppCoroutineScope
import com.ai.note.data.Constants
import com.ai.note.data.LocalPreferences
import com.ai.note.data.datasource.datastore.getDefaultSerializer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

  @Provides
  @Singleton
  fun localPreferencesSerializer(): Serializer<LocalPreferences> {
    val defaultSerializer = LocalPreferences.getDefaultInstance()
      .toBuilder()
      .setSwitch(true)
      .build()
    return getDefaultSerializer(defaultSerializer)
  }

  @Provides
  @Singleton
  fun localPreferenceDataStore(
    @ApplicationContext context: Context,
    serializer: Serializer<LocalPreferences>,
    appCoroutineScope: AppCoroutineScope,
  ): DataStore<LocalPreferences> = DataStoreFactory.create(
    serializer = serializer,
    produceFile = {
      context.dataStoreFile(Constants.LOCAL_PREFERENCES)
    },
    scope = appCoroutineScope,
  )
}
