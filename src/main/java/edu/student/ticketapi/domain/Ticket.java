package edu.student.ticketapi.domain;

import edu.student.ticketapi.exception.InvalidInputException;
import edu.student.ticketapi.exception.InvalidStatusTransitionException;

import java.text.Normalizer;

public class Ticket {
    private long id;
    private String title;
    private String description;
    private TicketStatus status;

    public void changeStatus(TicketStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        TicketStatus current=this.status;
        if((current==TicketStatus.OPEN&&newStatus==TicketStatus.IN_PROGRESS)||
                (current==TicketStatus.IN_PROGRESS&&newStatus==TicketStatus.CLOSED)||
                ((current==newStatus))){
            this.status=newStatus;
        }
        else throw new InvalidStatusTransitionException("Invalid status transition");
    }

    public void changeTitle(String title){
        if(this.status!=TicketStatus.OPEN) throw new InvalidStatusTransitionException("Only OPEN can change title");
        String normalizedTitle= Baseline.normalizeTitle(title);
        this.title=normalizedTitle;
    }

    public Ticket(long id,String title,String description){
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be positive");
        }

        String cleanDescription = description == null ? "" : description;

        if (cleanDescription.length() > 1000) {
            throw new InvalidInputException("Description too long");
        }
        this.id=id;
        this.title=Baseline.normalizeTitle(title);
        this.description=cleanDescription;
        this.status=TicketStatus.OPEN;
    }

    public Ticket(long id, String title,String description, TicketStatus status) {

        this(id, title, description);

        if (status == null) {
            throw new InvalidInputException("Status cannot be null");
        }

        this.status = status;
    }

    public long getId(){
        return this.id;
    }

    public String getTitle(){
        return this.title;
    }

    public String getDescription(){
        return this.description;
    }

    public TicketStatus getStatus(){
        return this.status;
    }

}
