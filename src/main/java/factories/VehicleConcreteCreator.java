package factories;

import models.CargoCar;
import models.Locomotive;
import models.MultipleUnit;
import models.PassengerCar;
import models.Vehicle;

public class VehicleConcreteCreator implements VehicleCreator {
  
  @Override
  public Vehicle createVehicle(String code, String description, String manufacturer, int year, 
      String purpose, String cargoType, String powerType, double maxSpeed, double maxPower, 
      int seatingCapacity, int standingCapacity, int bikeCapacity, int bedCapacity, int carCapacity, 
      double loadCapacity, double surfaceArea, double volume, String status) {
    switch (purpose) {
      case "PSVPVK":
        return new Locomotive(code, description, manufacturer, year, maxSpeed, status, powerType, maxPower);
    
      case "PSVP":
        return new MultipleUnit(code, description, manufacturer, year, maxSpeed, status, powerType, maxPower,
            seatingCapacity, standingCapacity, bikeCapacity, bedCapacity);

      case "PSBP":
        if (cargoType.equals("P"))
          return new PassengerCar(code, description, manufacturer, year, maxSpeed, status, 
              seatingCapacity, standingCapacity, bikeCapacity, bedCapacity);
        return new CargoCar(code, description, manufacturer, year, maxSpeed, status, carCapacity, 
            loadCapacity, surfaceArea, volume);

      default:
        System.out.println("Error: Unknown vehicle purpose, choices are PSVPVK, PSVP, PSBP.");
        return null;
    }
  }
}
