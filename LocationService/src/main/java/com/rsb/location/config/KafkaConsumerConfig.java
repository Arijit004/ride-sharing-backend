package com.rsb.location.config;

import com.rsb.shared.events.DriverStatusChangedEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.util.backoff.FixedBackOff;

import java.util.Map;

@Configuration
public class KafkaConsumerConfig {

    //A consumer factory tells that Spring Kafka uses to create Kafka Consumer instances.
    @Bean
    public ConsumerFactory<String, DriverStatusChangedEvent> consumerFactory() {
        //Custom json deserializer...
        //convert json kafka value to DriverStatusChangedEvent object
        JsonDeserializer<DriverStatusChangedEvent> valueDeserializer =
                new JsonDeserializer<>(DriverStatusChangedEvent.class);

        valueDeserializer.addTrustedPackages("com.rsb.shared.events");
        valueDeserializer.setUseTypeHeaders(false);


        //DefaultKafkaConsumerFactory bundles : Kafka configs, Key deserializer, Value deserializer
        //Spring uses this to spawn real Kafka consumers.
        return new DefaultKafkaConsumerFactory<>(
                //Kafka configs
                Map.of(
                        //BOOTSTRAP_SERVERS_CONFIG : localhost:9092 (Where Kafka is running).
                        ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092",
                        //GROUP_ID_CONFIG : location-service
                        //All consumers with this group id:
                        //  Share partitions
                        //  Each message is processed once per group
                        //  This is why multiple instances of location-service scale nicely.
                        ConsumerConfig.GROUP_ID_CONFIG, "location-service",
                        //AUTO_OFFSET_RESET_CONFIG = earliest
                        //If no offset exists for this group:
                        //  Start consuming from the beginning of the topic
                        ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest"
                ),
                //Key & Value deserializers:
                //Key deserializer : StringDeserializer means Kafka message key → String
                new StringDeserializer(),
                //Value deserializer : JsonDeserializer<>(Object.class, false)
                //This means :
                //  Kafka message value is JSON
                //  Convert it into a Java object
                //  No type headers required (false)
                //Because you used Object.class :
                //  Your listener will receive LinkedHashMap unless you manually cast
                //  This is generic but not type-safe
                //new JsonDeserializer<>(Object.class, false)

                //instead of object.class, we are using custom deserializer...
                valueDeserializer
        );
    }

    //This factory controls : Threading, Polling, Error handling, Retry & DLQ
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, DriverStatusChangedEvent> kafkaListenerContainerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, DriverStatusChangedEvent> factory = new ConcurrentKafkaListenerContainerFactory<>();
        //When a @KafkaListener is created, use this consumer config.
        factory.setConsumerFactory(consumerFactory());
        return factory;
    }



    //dlq+retry (check driverService for explanation)
    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<Object, Object> kafkaTemplate) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaTemplate, (record, ex) ->
                                new TopicPartition("driver.status.changed.dlq", record.partition())
        );

        return new DefaultErrorHandler(
                recoverer, new FixedBackOff(2000L, 3)
        );
    }
}
