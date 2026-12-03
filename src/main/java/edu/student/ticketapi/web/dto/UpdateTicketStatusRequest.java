package edu.student.ticketapi.web.dto;

import edu.student.ticketapi.domain.TicketStatus;

public class UpdateTicketStatusRequest {
    private TicketStatus status;

    public TicketStatus getStatus(){
        return  status;
    }

    public void setStatus(TicketStatus status){
        this.status=status;
    }
}
