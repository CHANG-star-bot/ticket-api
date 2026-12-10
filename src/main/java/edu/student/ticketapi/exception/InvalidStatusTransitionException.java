package edu.student.ticketapi.exception;

import java.security.PublicKey;

public class InvalidStatusTransitionException extends IllegalStateException{
    public InvalidStatusTransitionException(String message){
        super(message);
    }
}
