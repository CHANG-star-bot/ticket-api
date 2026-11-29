

public class Ticket {
    private long id;
    private String title;
    private String description;
    private TicketStatus status;

    public void changeStatus(TicketStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        this.status = newStatus;
    }

    public Ticket(long id,String title,String description){
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be positive");
        }

        String cleanDescription = description == null ? "" : description;

        if (cleanDescription.length() > 1000) {
            throw new IllegalArgumentException("Description too long");
        }
        this.id=id;
        this.title=Baseline.normalizeTitle(title);
        this.description=cleanDescription;
        this.status=TicketStatus.OPEN;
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
