package builders;

import java.util.List;
import models.Railway;
import models.Station;

public class RailwayDirector {
  private RailwayBuilder builder;

  public RailwayDirector(RailwayBuilder builder) {
    this.builder = builder;
  }

  public Railway constructRailway(String code, List<Station> stations) throws Exception {
    if (stations.size() < 2)
      throw new Exception("invalid railway '" + code + "', must contain more than 1 station.");
   
    builder.newRailway(code);
    double totalLength = 0;

    for (Station station : stations) {
      builder.addStation(station);
      totalLength += station.getDistFromPrevStation();
    }

    return builder.setLength(totalLength).build();
  }
}
