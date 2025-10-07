package builders;

import models.Composition;
import models.Vehicle;

public interface CompositionBuilder {
  CompositionConcreteBuilder newComposition(String code);

  CompositionConcreteBuilder addVehicle(Vehicle vehicle, String role);

  Composition build();
}
