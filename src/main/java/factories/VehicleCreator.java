package factories;

import models.Vehicle;

public interface VehicleCreator {
  public Vehicle createVehicle(String code, String description, String manufacturer, int year, 
      String purpose, String cargoType, String powerType, double maxSpeed, double maxPower, int seatingCapacity, 
      int standingCapacity, int bikeCapacity, int bedCapacity, int carCapacity, double loadCapacity, 
      double surfaceArea, double volume, String status);
}
