package com.ai.note.flowext.internal

import java.util.concurrent.atomic.AtomicBoolean as JavaAtomicBoolean

internal class AtomicBoolean constructor(value: Boolean) {
  private val atomic = JavaAtomicBoolean(value)

  var value: Boolean
    get() = atomic.get()
    set(value) = atomic.set(value)

  fun compareAndSet(expect: Boolean, update: Boolean): Boolean = atomic.compareAndSet(expect, update)

  fun getAndSet(value: Boolean): Boolean = atomic.getAndSet(value)
}
