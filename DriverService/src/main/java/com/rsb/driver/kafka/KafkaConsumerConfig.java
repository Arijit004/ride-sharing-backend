package com.rsb.driver.kafka;

import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

/*
    consumer end config : retry + dlq (dead letter queue)
    Dead Letter Queue (DLQ) in Apache Kafka is a mechanism used to handle messages that fail processing due to errors
    such as malformed data, schema validation issues, or application logic failures.
*/

@Configuration
public class KafkaConsumerConfig {

    /*
        What this method does (big picture) :
        If a Kafka consumer fails to process a message:
            It retries processing the message 3 times
            Waits 2 seconds between retries
            If it still fails, the message is sent to a Dead Letter Queue (DLQ) topic : user.created.dlq
    */

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<Object, Object> kafkaTemplate) {

        //Handles messages that cannot be processed even after retries
        //Publishes them to a DLQ topic
        //Important parts
        //Part	                        Meaning
        //kafkaTemplate	                Used to publish the failed record
        //(record, ex) -> ...	        Lambda that decides where to send the failed record
        //"user.created.dlq"	        DLQ topic name
        //record.partition()	        Keeps the same partition number
        DeadLetterPublishingRecoverer recoverer =
                new DeadLetterPublishingRecoverer(
                        kafkaTemplate,
                        (record, ex) ->
                                new TopicPartition("user.created.dlq", record.partition())
                );

        return new DefaultErrorHandler(
                recoverer,
                //FixedBackOff (retry policy)
                //Parameter	          Meaning
                //2000L	              Wait 2 seconds between retries
                //3	                  Retry 3 times
                //
                //This means:
                //Original attempt + 3 retries = 4 total attempts
                new FixedBackOff(2000L, 3)
        );
    }
}



/*
    Runtime flow (step-by-step)
    1. Consumer receives a Kafka message
    2. Listener throws an exception
    3. Spring Kafka:
        Waits 2 seconds
        Retries processing
    4. Repeats retry 3 times
    5. Still failing?
        Message is published to user.created.dlq
        Original offset is committed
    6. Consumer continues with next message
*/