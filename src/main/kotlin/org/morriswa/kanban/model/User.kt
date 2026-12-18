package org.morriswa.kanban.model

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.util.UUID

@JsonIgnoreProperties(ignoreUnknown = true)
data class User(
    val userId: UUID,
    val email: String,
    val displayName: String?,
    val profileImageURL: String? = null,
)
