package com.ssg.telcopulse.exception;

public class SubscriberNotFoundException extends RuntimeException{

    public SubscriberNotFoundException(Long id)
    {
        super("Subscriber with ID " + id +" not found");
    }

    public SubscriberNotFoundException(String msisdn)
    {
        super("Subscriber with msisdn " + msisdn + " not found");
    }

}
