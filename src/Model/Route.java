package Model;

/** Rute pelayanan beserta jarak dan harga tiketnya. */
public class Route {

    private long id;
    private String name;
    private double distanceKm;
    private long ticketPrice;

    public Route() {
    }

    public Route(String name, double distanceKm, long ticketPrice) {
        this.name = name;
        this.distanceKm = distanceKm;
        this.ticketPrice = ticketPrice;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public long getTicketPrice() {
        return ticketPrice;
    }

    public void setTicketPrice(long ticketPrice) {
        this.ticketPrice = ticketPrice;
    }
}
