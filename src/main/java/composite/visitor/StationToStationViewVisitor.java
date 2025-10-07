package composite.visitor;

import models.TimeTable;
import models.Train;
import models.Stage;
import models.Station;
import composite.RailComponent;

import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.HashMap;
import java.util.stream.Collectors;
import java.time.format.DateTimeFormatter;
import java.time.LocalTime;

public class StationToStationViewVisitor extends BaseViewVisitor {
  private final String startStation;
  private final String endStation;
  private final String targetDay;
  private final String columnFormat;
  private final LocalTime startTime;
  private final LocalTime endTime;
  private final List<RouteStation> routeStations = new ArrayList<>();
  private double cumulativeDistance = 0.0;
  private boolean isCollectingRoute = false;
  private boolean foundStart = false;
  private boolean routeComplete = false;

  private final Map<String, TrainTiming> trainTimings = new HashMap<>();

  private static class RouteStation {
    String name;
    String railCode;
    double distance;
    Map<String, String> departureTimes = new HashMap<>();

    RouteStation(String name, String railCode, double distance) {
      this.name = name;
      this.railCode = railCode;
      this.distance = distance;
    }
  }

  private static class TrainTiming {
    String departureTime;
    String arrivalTime;
    boolean isValid = false;

    void validate(LocalTime startWindow, LocalTime endWindow) {
      if (departureTime == null || arrivalTime == null)
        return;
      LocalTime departure = LocalTime.parse(departureTime, DateTimeFormatter.ofPattern("[H:mm][HH:mm]"));
      LocalTime arrival = LocalTime.parse(arrivalTime, DateTimeFormatter.ofPattern("[H:mm][HH:mm]"));
      isValid = departure.isAfter(startWindow) && departure.isBefore(endWindow) &&
          arrival.isAfter(startWindow) && arrival.isBefore(endWindow);
    }
  }

  public StationToStationViewVisitor(String startStation, String endStation, String day,
      String startTime, String endTime, String format) {
    this.startStation = startStation;
    this.endStation = endStation;
    this.targetDay = day;
    this.startTime = LocalTime.parse(startTime, timeFormatter);
    this.endTime = LocalTime.parse(endTime, timeFormatter);
    this.columnFormat = format != null ? format : "SPKV";
  }

  @Override
  public void visit(TimeTable timeTable) {
    // First pass: collect all trains and their times
    for (RailComponent trainComponent : timeTable.getChildren()) {
      ((Train) trainComponent).accept(this);
    }

    // Validate all train timings
    trainTimings.forEach((code, timing) -> timing.validate(startTime, endTime));

    // Remove trains that don't meet the time window criteria
    routeStations.forEach(rs -> {
      rs.departureTimes.entrySet().removeIf(entry -> !trainTimings.get(entry.getKey()).isValid);
    });

    // Generate the output with collected data
    generateOutput();
  }

  @Override
  public void visit(Train train) {
    // First verify this train serves both stations directly
    boolean servesStart = false;
    boolean servesEnd = false;

    // Check if train serves both stations in a valid sequence
    for (RailComponent stageComponent : train.getChildren()) {
      Stage stage = (Stage) stageComponent;

      if (!stage.getDays().contains(targetDay))
        continue;

      for (RailComponent stationComponent : stage.getChildren()) {
        Station station = (Station) stationComponent;
        if (station.getName().equals(startStation)) {
          servesStart = true;
        }
        if (servesStart && station.getName().equals(endStation)) {
          servesEnd = true;
        }
      }
    }

    // Only process if train serves both stations in correct order
    if (servesStart && servesEnd) {
      String trainCode = train.getCode();
      trainTimings.put(trainCode, new TrainTiming());

      isCollectingRoute = false;
      foundStart = false;
      cumulativeDistance = 0.0;
      routeComplete = false;

      for (RailComponent stageComponent : train.getChildren()) {
        Stage stage = (Stage) stageComponent;
        if (stage.getDays().contains(targetDay)) {
          stage.accept(this);
          if (routeComplete)
            break;
        }
      }
    }
  }

  @Override
  public void visit(Stage stage) {
    String trainCode = ((Train) stage.getParent()).getCode();
    TrainTiming timing = trainTimings.get(trainCode);

    // If we've already completed a route for this train, skip processing
    if (routeComplete)
      return;

    for (RailComponent stationComponent : stage.getChildren()) {
      Station station = (Station) stationComponent;

      if (!isCollectingRoute && station.getName().equals(startStation)) {
        isCollectingRoute = true;
        foundStart = true;
        cumulativeDistance = 0.0;
        timing.departureTime = station.getDepartureTime();
      }

      if (isCollectingRoute) {
        if (!foundStart) {
          cumulativeDistance += station.getDistFromPrevStation();
        }
        foundStart = false;

        if (station.getName().equals(endStation)) {
          // Add final station data
          RouteStation routeStation = routeStations.stream()
              .filter(rs -> rs.name.equals(station.getName()))
              .findFirst()
              .orElseGet(() -> {
                RouteStation rs = new RouteStation(station.getName(), stage.getCode(), cumulativeDistance);
                routeStations.add(rs);
                return rs;
              });

          routeStation.departureTimes.put(trainCode, station.getDepartureTime());
          timing.arrivalTime = station.getDepartureTime();
          isCollectingRoute = false;
          routeComplete = true;
          return;
        }

        RouteStation routeStation = routeStations.stream()
            .filter(rs -> rs.name.equals(station.getName()))
            .findFirst()
            .orElseGet(() -> {
              RouteStation rs = new RouteStation(station.getName(), stage.getCode(), cumulativeDistance);
              routeStations.add(rs);
              return rs;
            });

        routeStation.departureTimes.put(trainCode, station.getDepartureTime());
      }
    }
  }

  @Override
  public void visit(Station station) {
  }

  private void generateOutput() {
    if (routeStations.isEmpty()) {
      output.append("No routes found between specified stations for the given criteria.\n\n");
      return;
    }

    // Get validated train codes
    Set<String> trainCodes = routeStations.stream()
        .flatMap(rs -> rs.departureTimes.keySet().stream())
        .filter(code -> trainTimings.get(code).isValid)
        .sorted()
        .collect(Collectors.toCollection(LinkedHashSet::new));

    // Column widths
    int distWidth = 8;
    int railWidth = 6;
    int stationWidth = 25;
    int timeWidth = 9;

    // Parse format string to get column order
    List<Character> columns = columnFormat.chars()
        .mapToObj(ch -> (char) ch)
        .filter(ch -> ch == 'S' || ch == 'P' || ch == 'K' || ch == 'V')
        .collect(Collectors.toList());

    // If no valid format provided, use default SPKV
    if (columns.isEmpty()) {
      columns = Arrays.asList('S', 'P', 'K', 'V');
    }

    // Generate header
    StringBuilder header = new StringBuilder();
    StringBuilder separator = new StringBuilder();

    // Build the header and separator based on column order
    for (char col : columns) {
      switch (col) {
        case 'S':
          header.append(String.format("| %-" + stationWidth + "s ", "Station"));
          separator.append("+" + "-".repeat(stationWidth + 2));
          break;
        case 'P':
          header.append(String.format("| %-" + railWidth + "s ", "Rail"));
          separator.append("+" + "-".repeat(railWidth + 2));
          break;
        case 'K':
          header.append(String.format("| %-" + distWidth + "s ", "Dist."));
          separator.append("+" + "-".repeat(distWidth + 2));
          break;
        case 'V':
          for (String trainCode : trainCodes) {
            header.append(String.format("| %-" + timeWidth + "s ", trainCode));
            separator.append("+" + "-".repeat(timeWidth + 2));
          }
          break;
      }
    }
    header.append("|\n");
    separator.append("+\n");

    // Add header and border to output
    output.append(separator);
    output.append(header);
    output.append(separator);

    // Add each station's data
    for (RouteStation rs : routeStations) {
      StringBuilder row = new StringBuilder();

      // Build each row based on column order
      for (char col : columns) {
        switch (col) {
          case 'S':
            row.append(String.format("| %-" + stationWidth + "s ", rs.name));
            break;
          case 'P':
            row.append(String.format("| %-" + railWidth + "s ", rs.railCode));
            break;
          case 'K':
            row.append(String.format("| %" + distWidth + ".1f ", rs.distance));
            break;
          case 'V':
            for (String trainCode : trainCodes) {
              String time = rs.departureTimes.getOrDefault(trainCode, "  -  ");
              row.append(String.format("| %-" + timeWidth + "s ", time));
            }
            break;
        }
      }
      row.append("|\n");
      output.append(row);
    }

    output.append(separator);
    output.append("\n");
  }
}