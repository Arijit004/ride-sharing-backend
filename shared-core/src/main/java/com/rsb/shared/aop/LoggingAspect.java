package com.rsb.shared.aop;

import org.aspectj.lang.*;
import org.aspectj.lang.annotation.*;
import org.slf4j.*;
import org.springframework.stereotype.Component;

//@Aspect tells Spring : “This class contains AOP advice”
@Aspect
@Component
public class LoggingAspect {

    //Creates a logger for this class
    //static final → one instance, thread-safe
    //Uses SLF4J → backend can be changed without code changes
    private static final Logger log =
            LoggerFactory.getLogger(LoggingAspect.class);

    //This/@Around is the pointcut expression
    //It means:
    //Part	                Meaning
    //execution(*)	        Any return type
    //com.rsb..	            com.rsb sub-package
    //service..	            Only packages named service
    //*(..)	                Any method, any arguments
    //meaning : Intercepts all service-layer methods
    @Around("execution(* com.rsb..service..*(..))")
    //ProceedingJoinPoint → lets you:
    //Run the original method
    //Measure time
    //Catch exceptions
    public Object logExecution(ProceedingJoinPoint pjp) throws Throwable {
        //Captures method start timestamp. Used to calculate execution duration
        long start = System.currentTimeMillis();
        //START Log
        log.info("START {}", pjp.getSignature());
        //Calls the actual business method
        //Without this → method will never execute
        //Captures return value
        Object result = pjp.proceed();
        //END Log. Logs execution time. Helps detect: Slow services & Performance bottlenecks
        log.info("END {} took {} ms",
                pjp.getSignature(),
                System.currentTimeMillis() - start);
        //Returns original method’s response
        //Caller remains completely unaware of AOP
        return result;
    }
}




/*
    why adding logExecution() aspect :
        This aspect is thread-safe
            No shared mutable state
            Each request has its own stack variables

        Architectural Value
            This is a classic cross-cutting concern:
            ✔ No logging code in services
            ✔ Centralized performance monitoring
            ✔ Clean business logic
            ✔ Zero code duplication

        When This Runs
            Controller
               ↓
            Service  ← AOP intercepts here
               ↓
            Repository

        This aspect:
            Intercepts all service methods
            Logs start + end + execution time
            Adds zero coupling to business code
            Is production-grade
*/