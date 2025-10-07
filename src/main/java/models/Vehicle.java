package models;

public abstract class Vehicle {
  protected String code;
  protected String description;
  protected String manufacturer;
  protected int year;
  protected String purpose;
  protected double maxSpeed;
  protected String status;

  public Vehicle(String code, String description, String manufacturer, 
      int year, String purpose, double maxSpeed, String status) {
    this.code = code;
    this.description = description;
    this.manufacturer = manufacturer;
    this.year = year;
    this.purpose = purpose;
    this.maxSpeed = maxSpeed;
    this.status = status;
  }

  public String getCode() {
    return code;
  }

  public String getDescription() {
    return description;
  }

  public String getManufacturer() {
    return manufacturer;
  }

  public int getYear() {
    return year;
  }

  public String getPurpose() {
    return purpose;
  }

  public double getMaxSpeed() {
    return maxSpeed;
  }

  public String getStatus() {
    return status;
  }

  @Override
  public String toString() {
    return String.format(
        "| %-10s | %-70s | %-4s | %-7s | %-16s |",
        code, description, year, purpose, maxSpeed
    );
  }
}

