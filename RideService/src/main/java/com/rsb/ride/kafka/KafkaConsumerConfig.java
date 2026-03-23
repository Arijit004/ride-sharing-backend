package com.rsb.ride.kafka;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.ExponentialBackOff;

/*
    This gives you : retries, backoff, DLQ publishing, observability
*/


@Configuration
@EnableKafka
@Slf4j
public class KafkaConsumerConfig {
    @Bean
    public DefaultErrorHandler errorHandler(KafkaTemplate<Object, Object> kafkaTemplate) {

        // Exponential backoff
        ExponentialBackOff backOff = new ExponentialBackOff(5_000, 2.0);
        backOff.setMaxInterval(60_000);

        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaTemplate,
                (record, ex) ->
                    new TopicPartition(
                            "ride.assigned.dlq",
                            record.partition()
                    )
        );

        DefaultErrorHandler handler = new DefaultErrorHandler(recoverer, backOff);

        handler.setRetryListeners((record, ex, deliveryAttempt) -> {
            log.warn(
                    "Retry attempt {} for event {}",
                    deliveryAttempt,
                    record.value()
            );
        });

        return handler;
    }
}
