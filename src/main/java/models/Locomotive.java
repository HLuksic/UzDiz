package models;

public class Locomotive extends Vehicle {
  protected String powerType;
  private double maxPower;

  public Locomotive(String code, String description, String manufacturer, int year,
      double maxSpeed, String status, String powerType, double maxPower) {
    super(code, description, manufacturer, year, "PSVPVK", maxSpeed, status);
    this.powerType = powerType;
    this.maxPower = maxPower;
  }

  public String getPowerType() {
    return powerType;
  }

  public double getMaxPower() {
    return maxPower;
  }

  @Override
  public String toString() {
    return String.format(super.toString() + " %-5s |", powerType);
  }
}
