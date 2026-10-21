package org.morriswa.kanban.model

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.time.Instant
import java.util.UUID

@JsonIgnoreProperties(ignoreUnknown = true)
data class TeamWire(
    val teamId: UUID?,
    val userId: UUID?,
    val teamName: String?,
    val dateCreated: Instant?,
)
