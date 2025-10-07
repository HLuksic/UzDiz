package models;

public class PassengerCar extends Vehicle {
  private int seatingCapacity;
  private int standingCapacity;
  private int bikeCapacity;
  private int bedCapacity;

  public PassengerCar(String code, String description, String manufacturer, int year,
      double maxSpeed, String status, int seatingCapacity, int standingCapacity, int bikeCapacity,
      int bedCapacity) {
    super(code, description, manufacturer, year, "PSBP", maxSpeed, status);
    this.seatingCapacity = seatingCapacity;
    this.standingCapacity = seatingCapacity;
    this.bikeCapacity = bikeCapacity;
    this.bedCapacity = bedCapacity;
  }

  public int getBikeCapacity() {
    return bikeCapacity;
  }

  public int getBedCapacity() {
    return bedCapacity;
  }

  public int getSeatingCapacity() {
    return seatingCapacity;
  }

  public int getStandingCapacity() {
    return standingCapacity;
  }

  @Override
  public String toString() {
    return super.toString() + "       |";
  }
}
