package models;

import java.util.ArrayList;
import java.util.List;

public class Composition {
  private String code;
  private List<Vehicle> vehicles;
  private List<String> roles;

  public Composition(String code) {
    this.code = code;
    this.vehicles = new ArrayList<>();
    this.roles = new ArrayList<>();
  }

  public void addVehicle(Vehicle vehicle, String role) {
    vehicles.add(vehicle);
    roles.add(role);
  }

  public String getCode() {
    return code;
  }

  public List<Vehicle> getVehicles() {
    return new ArrayList<>(vehicles);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder("");
    for (int i = 0; i < vehicles.size(); i++) {
      sb.append("| %-12s ".formatted(roles.get(i))).append(vehicles.get(i)).append("\n");
    }
    return sb.toString();
  }
}
