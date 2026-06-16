package com.ai.note.data.datasource.datastore

import androidx.collection.ArrayMap
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.google.protobuf.GeneratedMessageLite
import com.google.protobuf.InvalidProtocolBufferException
import java.io.InputStream
import java.io.OutputStream
import java.lang.reflect.Method

private val parseFromMethodCache = ArrayMap<Class<out GeneratedMessageLite<*, *>>, Method>()
private val getDefaultInstanceMethodCache =
  ArrayMap<Class<out GeneratedMessageLite<*, *>>, Method>()

private fun <T : GeneratedMessageLite<T, *>> getParseFromMethod(clazz: Class<T>): (InputStream) -> T = { inputStream ->
  val method =
    parseFromMethodCache.getOrPut(clazz) { clazz.getMethod("parseFrom", InputStream::class.java) }

  try {
    @Suppress("UNCHECKED_CAST")
    method.invoke(null, inputStream) as T
  } catch (exception: InvalidProtocolBufferException) {
    throw CorruptionException("Cannot read proto.", exception)
  }
}

private fun <T : GeneratedMessageLite<T, *>> getDefaultInstanceMethod(clazz: Class<T>): () -> T = {
  try {
    @Suppress("UNCHECKED_CAST")
    getDefaultInstanceMethodCache.getOrPut(clazz) { clazz.getMethod("getDefaultInstance") }
      .invoke(null) as T
  } catch (exception: ReflectiveOperationException) {
    // Catches NoSuchMethodException, IllegalAccessException, InvocationTargetException
    throw CorruptionException("Cannot read proto.", exception)
  } catch (exception: ClassCastException) {
    // Catches type casting issues
    throw CorruptionException("Cannot read proto.", exception)
  }
}

class DefaultSerializer<T : GeneratedMessageLite<T, *>>(private val clazz: Class<T>) : Serializer<T> {
  override val defaultValue: T get() = getDefaultInstanceMethod(clazz)()

  override suspend fun readFrom(input: InputStream): T = getParseFromMethod(clazz)(input)

  override suspend fun writeTo(t: T, output: OutputStream) = t.writeTo(output)
}

class DefaultSerializerDefaultRef<T : GeneratedMessageLite<T, *>>(private val clazz: Class<T>, private val default: T) :
  Serializer<T> {
  override val defaultValue: T get() = default

  override suspend fun readFrom(input: InputStream): T = getParseFromMethod(clazz)(input)

  override suspend fun writeTo(t: T, output: OutputStream) = t.writeTo(output)
}

inline fun <reified T : GeneratedMessageLite<T, *>> getDefaultSerializer(): Serializer<T> = DefaultSerializer(
  T::class.java,
)

inline fun <reified T : GeneratedMessageLite<T, *>> getDefaultSerializer(default: T): Serializer<T> =
  DefaultSerializerDefaultRef(
    T::class.java,
    default,
  )
