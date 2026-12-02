package Model;

/** Konfigurasi biaya operasional yang diisi kasir di PriceConfiguration. */
public class PriceConfig {

    private double fuelPrice;
    private double kmPerLiter;
    private double routineCheck;
    private double driverEmergency;
    private double salary;
    private double vehicleRent;
    private double vehicleOperational;
    private double vehicleEmergency;
    private double unitMaintenance;
    private double vehicleTax;
    private double businessTax;
    private double unitDepreciation;
    private int targetPassengers;
    private long fixedCostDaily;

    public PriceConfig() {
    }

    public double getFuelPrice() {
        return fuelPrice;
    }

    public void setFuelPrice(double fuelPrice) {
        this.fuelPrice = fuelPrice;
    }

    public double getKmPerLiter() {
        return kmPerLiter;
    }

    public void setKmPerLiter(double kmPerLiter) {
        this.kmPerLiter = kmPerLiter;
    }

    public double getRoutineCheck() {
        return routineCheck;
    }

    public void setRoutineCheck(double routineCheck) {
        this.routineCheck = routineCheck;
    }

    public double getDriverEmergency() {
        return driverEmergency;
    }

    public void setDriverEmergency(double driverEmergency) {
        this.driverEmergency = driverEmergency;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public double getVehicleRent() {
        return vehicleRent;
    }

    public void setVehicleRent(double vehicleRent) {
        this.vehicleRent = vehicleRent;
    }

    public double getVehicleOperational() {
        return vehicleOperational;
    }

    public void setVehicleOperational(double vehicleOperational) {
        this.vehicleOperational = vehicleOperational;
    }

    public double getVehicleEmergency() {
        return vehicleEmergency;
    }

    public void setVehicleEmergency(double vehicleEmergency) {
        this.vehicleEmergency = vehicleEmergency;
    }

    public double getUnitMaintenance() {
        return unitMaintenance;
    }

    public void setUnitMaintenance(double unitMaintenance) {
        this.unitMaintenance = unitMaintenance;
    }

    public double getVehicleTax() {
        return vehicleTax;
    }

    public void setVehicleTax(double vehicleTax) {
        this.vehicleTax = vehicleTax;
    }

    public double getBusinessTax() {
        return businessTax;
    }

    public void setBusinessTax(double businessTax) {
        this.businessTax = businessTax;
    }

    public double getUnitDepreciation() {
        return unitDepreciation;
    }

    public void setUnitDepreciation(double unitDepreciation) {
        this.unitDepreciation = unitDepreciation;
    }

    public int getTargetPassengers() {
        return targetPassengers;
    }

    public void setTargetPassengers(int targetPassengers) {
        this.targetPassengers = targetPassengers;
    }

    public long getFixedCostDaily() {
        return fixedCostDaily;
    }

    public void setFixedCostDaily(long fixedCostDaily) {
        this.fixedCostDaily = fixedCostDaily;
    }
}
