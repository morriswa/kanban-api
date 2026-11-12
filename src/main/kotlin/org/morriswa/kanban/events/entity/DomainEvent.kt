package org.morriswa.kanban.events.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Generated
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.generator.EventType
import org.hibernate.type.SqlTypes
import tools.jackson.databind.JsonNode
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "domain_event")
class DomainEvent(
    @Id
    @Generated(event = [EventType.INSERT])
    @Column(name = "event_id", nullable = false, updatable = false, insertable = false)
    var eventId: UUID? = null,
    @Column(name = "event_domain", nullable = false, updatable = false)
    var eventDomain: String,
    @Column(name = "state_id", nullable = false, updatable = false)
    var stateId: UUID,
    @Column(name = "event_type", nullable = false, updatable = false)
    var eventType: String,
    @Generated(event = [EventType.INSERT])
    @Column(name = "date_committed", nullable = false, updatable = false, insertable = false)
    var dateCommitted: Instant? = null,
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, updatable = false)
    var data: JsonNode,
)
