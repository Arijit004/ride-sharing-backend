package com.rsb.shared.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/*
    purpose of this class : To enable asynchronous method execution in your Spring Boot application and define a custom thread pool to run those async tasks.

    This class tells Spring:
        "Allow methods annotated with @Async to run in background threads."
        "Use this specific thread pool (driverExecutor) to execute those background tasks."

    Why Do We Need It?
        By default:
            Spring runs everything synchronously (one request thread handles everything).
            Long-running tasks block the request thread.
            That reduces scalability.

        This config allows :
            ✔ Non-blocking background execution
            ✔ Controlled concurrency
            ✔ Better performance under load
            ✔ Custom thread naming and tuning
*/


@Configuration
/*
    @EnableAsync is the most important annotation here.
    It tells Spring:
        “Look for methods annotated with @Async and run them in a separate thread.”
        Without this → @Async does nothing.

    Internally it:
        creates proxy wrappers
        intercepts method calls
        delegates execution to a thread pool
*/
@EnableAsync
public class AsyncConfig {
    /*
        Bean name = driverExecutor
        This lets you use it like : @Async("driverExecutor")
        So you can control which thread pool executes which task.
    */
    @Bean(name = "driverExecutor")
    public Executor driverExecutor() {
        /*
            ThreadPoolTaskExecutor is the Spring's wrapper around Java's ThreadPoolExecutor, which provides :
            lifecycle management, monitoring, integration with Spring

            Spring thread pool works like this :
            1. Use core threads (5)
            2. Fill queue (200)
            3. Create extra threads (up to 20)
            4. Reject tasks

            Example async method:
            @Async("driverExecutor")
            public void assignDriver(Order order){
                // long running logic
            }
            When called: Controller thread → submits task → driverExecutor thread executes → controller thread returns immediately

            Real Use Case (Relevant to Your Delivery App)
            This executor is perfect for:
            Task	                Why async
            Driver matching	        heavy geo queries
            Notifications	        slow external API
            Payment confirmation	third-party delay
            Route optimization	    CPU heavy
        */
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);    //Minimum threads always alive = 5 (Even if idle → these threads stay running)
        executor.setMaxPoolSize(20);    //Maximum threads allowed = 20 (If load increases : threads scale from 5 → 20)
        executor.setQueueCapacity(200); //Task queue size = 200. Meaning: If 5 threads busy → tasks wait in queue. Queue fills → then new threads created (up to 20)
        executor.setThreadNamePrefix("driver-async-"); //Thread names become: driver-async-1, driver-async-2, driver-async-3. Helpful for : debugging logs, monitoring, tracing
        executor.initialize(); //Initializes pool + registers it.
        return executor;
    }


    @Bean(name = "rideExecutor")
    public Executor rideExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);        // always alive threads
        executor.setMaxPoolSize(20);        // max threads
        executor.setQueueCapacity(200);     // waiting queue
        executor.setThreadNamePrefix("ride-async-");
        executor.initialize();
        return executor;
    }


    @Bean(name = "userExecutor")
    public Executor userExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(200);
        executor.setThreadNamePrefix("user-async-");
        executor.initialize();
        return executor;
    }

    @Bean(name = "locationExecutor")
    public Executor locationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);        // always alive threads
        executor.setMaxPoolSize(20);        // max threads under load
        executor.setQueueCapacity(100);     // waiting tasks
        executor.setThreadNamePrefix("location-async-");
        executor.initialize();
        return executor;
    }
}
