package edu.student.ticketapi.web.dto;

public class CreateTicketRequest {//DTO(data transform object)DTO 是装载和传递数据的对象，不是处理业务的方法。
    private String title;
    private String description;

    public CreateTicketRequest(){

    }

    public String getTitle(){
        return title;
    }

    public void setTitle(String title){
        this.title=title;
    }

    public String getDescription(){
        return description;
    }

    public void setDescription(String description){
        this.description=description;
    }
}
