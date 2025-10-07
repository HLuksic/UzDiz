package builders;

import java.util.List;
import models.Composition;
import models.Vehicle;

public class CompositionDirector {
  private CompositionBuilder builder;

  public CompositionDirector(CompositionBuilder builder) {
    this.builder = builder;
  }

  public Composition constructComposition(String code, List<Vehicle> vehicles, List<String> roles) throws Exception {
    if (vehicles.size() < 2 || roles.size() < 2)
      throw new Exception("invalid composition '" + code + "', must contain more than 1 vehicle.");
    
    if (vehicles.size() != roles.size())
      throw new Exception("invalid composition '" + code + "', number of vehicles and roles must match.");
    
    if (!roles.getFirst().equals("P") || !vehicles.getFirst().getPurpose().equals("PSVPVK"))
      throw new Exception("invalid composition '" + code + "', first vehicle must be powered.");

    builder.newComposition(code);
    for (int i = 0; i < vehicles.size(); i++)
      builder.addVehicle(vehicles.get(i), roles.get(i));
      
    return builder.build();
  }
}
