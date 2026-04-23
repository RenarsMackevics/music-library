package application;

public class Guitar {

    private int id;
    private String body;
    private String note;
    private String neck;
    private String pickups;
    private int price;

    public Guitar(int id, String body, String neck, String pickups, int price, String note) {
        this.id = id;
        this.body = body;
        this.neck = neck;
        this.pickups = pickups;
        this.price = price;
        this.note = note;
    }

    public Guitar(String body, String neck, String pickups, int price, String note) {
        this.body = body;
        this.neck = neck;
        this.pickups = pickups;
        this.price = price;
        this.note = note;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getNeck() {
        return neck;
    }

    public void setNeck(String neck) {
        this.neck = neck;
    }

    public String getPickups() {
        return pickups;
    }

    public void setPickups(String pickups) {
        this.pickups = pickups;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}