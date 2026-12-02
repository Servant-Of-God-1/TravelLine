package Model;

/** Jadwal keberangkatan harian: satu kendaraan melayani satu rute pada rentang jam tertentu.
 *  Atribut vehicleCode, routeName, routePrice, dan freeSeats hanya terisi bila data diambil dengan join. */
public class Schedule {

    private long id;
    private long vehicleId;
    private String vehicleCode;
    private long routeId;
    private String routeName;
    private long routePrice;
    private String departureTime;
    private String estimateTime;
    private int freeSeats;

    public Schedule() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getVehicleCode() {
        return vehicleCode;
    }

    public void setVehicleCode(String vehicleCode) {
        this.vehicleCode = vehicleCode;
    }

    public long getRouteId() {
        return routeId;
    }

    public void setRouteId(long routeId) {
        this.routeId = routeId;
    }

    public String getRouteName() {
        return routeName;
    }

    public void setRouteName(String routeName) {
        this.routeName = routeName;
    }

    public long getRoutePrice() {
        return routePrice;
    }

    public void setRoutePrice(long routePrice) {
        this.routePrice = routePrice;
    }

    public String getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(String departureTime) {
        this.departureTime = departureTime;
    }

    public String getEstimateTime() {
        return estimateTime;
    }

    public void setEstimateTime(String estimateTime) {
        this.estimateTime = estimateTime;
    }

    public int getFreeSeats() {
        return freeSeats;
    }

    public void setFreeSeats(int freeSeats) {
        this.freeSeats = freeSeats;
    }
}
