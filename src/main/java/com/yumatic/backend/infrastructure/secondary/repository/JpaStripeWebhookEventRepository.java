package com.yumatic.backend.infrastructure.secondary.repository;

import com.yumatic.backend.infrastructure.secondary.entity.StripeWebhookEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaStripeWebhookEventRepository extends JpaRepository<StripeWebhookEventEntity, String> {

    @Modifying
    @Query(value = """
            INSERT INTO stripe_webhook_events (event_id, processed_at)
            VALUES (:eventId, CURRENT_TIMESTAMP)
            ON CONFLICT (event_id) DO NOTHING
            """, nativeQuery = true)
    int markProcessed(@Param("eventId") String eventId);
}
