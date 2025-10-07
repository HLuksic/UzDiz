package builders;

import models.Composition;
import models.Vehicle;

public class CompositionConcreteBuilder implements CompositionBuilder {
  private Composition composition;

  @Override
  public CompositionConcreteBuilder newComposition(String code) {
    this.composition = new Composition(code);
    return this;
  }

  @Override
  public CompositionConcreteBuilder addVehicle(Vehicle vehicle, String role) {
    composition.addVehicle(vehicle, role);
    return this;
  }

  @Override
  public Composition build() {
    return composition;
  }
}

