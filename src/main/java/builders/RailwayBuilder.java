package builders;

import models.Railway;
import models.Station;

public interface RailwayBuilder {
  RailwayConcreteBuilder newRailway(String code);

  RailwayConcreteBuilder setLength(double length);
  
  RailwayConcreteBuilder addStation(Station station);

  Railway build();
}
