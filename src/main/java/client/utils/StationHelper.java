package client.utils;

import java.util.List;
import models.Station;

public class StationHelper {
  public static void printStations(List<Station> stations) {
    stations.getFirst().setCumulativeDist(0.0);

    if (stations.getFirst().getId() < stations.getLast().getId()) {
      stations.forEach((s) -> {
        if (s.getId() != stations.getFirst().getId())
          s.setCumulativeDist(s.getCumulativeDist() + s.getDistFromPrevStation());
        System.out.print(s);
      });
    } else {
      stations.forEach((s) -> {
        System.out.print(s);
        s.setCumulativeDist(s.getCumulativeDist() + s.getDistFromPrevStation());
      });
    }
    // stations.getFirst().setCumulativeDist(0.0);
  }
}
