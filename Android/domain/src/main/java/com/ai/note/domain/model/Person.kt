package com.ai.note.domain.model

data class Person(val name: String, val age: Int) {
  companion object {
    val EMPTY = Person(name = "", age = 0)
  }
}
