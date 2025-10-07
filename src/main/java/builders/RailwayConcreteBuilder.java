package builders;

import models.Railway;
import models.Station;

public class RailwayConcreteBuilder implements RailwayBuilder {
  private Railway railway;

  @Override
  public RailwayConcreteBuilder newRailway(String code) {
    railway = new Railway(code);
    return this;
  }

  @Override
  public RailwayConcreteBuilder setLength(double length) {
    this.railway.setLength(length);
    return this;
  }

  @Override
  public RailwayConcreteBuilder addStation(Station station) {
    railway.addStation(station);
    return this;
  }

  @Override
  public Railway build() {
    return railway;
  }
}

