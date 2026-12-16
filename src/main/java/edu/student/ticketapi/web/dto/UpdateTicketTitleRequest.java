package edu.student.ticketapi.web.dto;

public class UpdateTicketTitleRequest {
    private String title;
    public String getTitle(){return title;}
    public void setTitle(String title){
        this.title=title;
    }
}
