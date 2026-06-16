package com.ai.note.domain.model

/*
 * Created by DucHH on 17/11/25
 */

data class MeetingList(
  val meetings: List<Meeting>,
  val pagination: Pagination,
)

data class Pagination(
  val page: Int,
  val pageSize: Int,
  val total: Int,
)

