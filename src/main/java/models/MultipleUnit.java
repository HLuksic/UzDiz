package models;

public class MultipleUnit extends Vehicle {
  protected String powerType;
  private double maxPower;
  private int seatingCapacity;
  private int standingCapacity;
  private int bikeCapacity;
  private int bedCapacity;

  public MultipleUnit(String code, String description, String manufacturer, int year,
      double maxSpeed, String status, String powerType, double maxPower,
      int seatingCapacity, int standingCapacity, int bikeCapacity, int bedCapacity) {
    super(code, description, manufacturer, year, "PSVP", maxSpeed, status);
    this.powerType = powerType;
    this.maxPower = maxPower;
    this.seatingCapacity = seatingCapacity;
    this.standingCapacity = standingCapacity;
    this.bikeCapacity = bikeCapacity;
    this.bedCapacity = bedCapacity;
  }

  public String getPowerType() {
    return powerType;
  }

  public double getMaxPower() {
    return maxPower;
  }

  public int getSeatingCapacity() {
    return seatingCapacity;
  }

  public int getStandingCapacity() {
    return standingCapacity;
  }

  public int getBikeCapacity() {
    return bikeCapacity;
  }

  public int getBedCapacity() {
    return bedCapacity;
  }

  @Override
  public String toString() {
    return String.format(super.toString() + " %-5s |", powerType);
  }
}
