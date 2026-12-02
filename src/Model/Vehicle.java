package Model;

/** Kendaraan (armada) milik perusahaan. */
public class Vehicle {

    private long id;
    private String code;

    public Vehicle() {
    }

    public Vehicle(String code) {
        this.code = code;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
