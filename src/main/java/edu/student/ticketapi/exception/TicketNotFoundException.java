package edu.student.ticketapi.exception;

public class TicketNotFoundException extends IllegalArgumentException {
    public TicketNotFoundException(String message){
        super(message);
    }
}
