package com.ai.note.flowext.internal

import java.util.concurrent.atomic.AtomicReference as JavaAtomicReference

internal class AtomicRef<T> constructor(initialValue: T) {
  private val atomic = JavaAtomicReference(initialValue)

  var value: T
    get() = atomic.get()
    set(value) = atomic.set(value)

  fun compareAndSet(expect: T, update: T): Boolean = atomic.compareAndSet(expect, update)
}
