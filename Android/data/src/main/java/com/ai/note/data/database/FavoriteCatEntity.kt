package com.ai.note.data.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.Instant

@Entity(tableName = "favorite_cats")
data class FavoriteCatEntity(
  @PrimaryKey
  @ColumnInfo(name = "id")
  val id: String,
  @ColumnInfo(name = "url")
  val url: String,
  @ColumnInfo(name = "name")
  val name: String,
  @ColumnInfo(name = "description")
  val description: String,
  @ColumnInfo(name = "origin")
  val origin: String,
  @ColumnInfo(name = "created_at")
  val createdAt: Instant,
)
