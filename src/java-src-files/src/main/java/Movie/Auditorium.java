package Movie;
 
public class Auditorium {
    private final int auditoriumId;
    private final String name;
 
    public Auditorium(int auditoriumId, String name) {
        this.auditoriumId = auditoriumId;
        this.name = name;
    }
 
    public int getAuditoriumId() {
        return auditoriumId;
    }
 
    public String getName() {
        return name;
    }
 
    @Override
    public String toString() {
        return name;
    }
}