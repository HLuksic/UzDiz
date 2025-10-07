package models;

public class CargoCar extends Vehicle {
  private int carCapacity;
  private double loadCapacity;
  private double surfaceArea;
  private double volume;

  public CargoCar(String code, String description, String manufacturer, int year,
      double maxSpeed, String status, int carCapacity, double loadCapacity,
      double surfaceArea, double volume) {
    super(code, description, manufacturer, year, "PSBP", maxSpeed, status);
    this.carCapacity = carCapacity;
    this.loadCapacity = loadCapacity;
    this.surfaceArea = surfaceArea;
    this.volume = volume;
  }

  public int getCarCapacity() {
    return carCapacity;
  }

  public double getLoadCapacity() {
    return loadCapacity;
  }

  public double getSurfaceArea() {
    return surfaceArea;
  }

  public double getVolume() {
    return volume;
  }

  @Override
  public String toString() {
    return super.toString() + "       |";
  }
}
