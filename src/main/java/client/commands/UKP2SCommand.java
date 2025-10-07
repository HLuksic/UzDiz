package client.commands;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import composite.RailComponent;
import models.*;
import strategy.*;
import data.Repository;

public class UKP2SCommand extends BaseCommand {
  private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("d.M.yyyy.");
  private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("[H:mm][HH:mm]");

  public UKP2SCommand(Repository repository) {
    super(repository, "UKP2S", "UKP2S station - station - dd.mm.yyyy. - hh:mm - hh:mm - purchaseType(WM/B/V)");
  }

  // TODO: udaljenosti nekad nisu točne

  @Override
  public void execute(String[] parts) {
    if (!validateCommand(parts))
      return;

    try {
      String[] args = parseArgs(parts[1]);
      if (args == null)
        return;

      String startStation = args[0];
      String endStation = args[1];
      LocalDate travelDate = LocalDate.parse(args[2], DATE_FORMATTER);
      LocalTime earliestDeparture = LocalTime.parse(args[3], TIME_FORMATTER);
      LocalTime latestArrival = LocalTime.parse(args[4], TIME_FORMATTER);
      String purchaseMode = args[5];

      if (!validatePurchaseMode(purchaseMode))
        return;

      // Find all possible routes
      List<Route> routes = findAllRoutes(startStation, endStation, travelDate,
          earliestDeparture, latestArrival);

      if (routes.isEmpty()) {
        System.out.println("No routes found for the specified criteria.\n");
        return;
      }

      // Calculate prices and print routes
      calculatePricesAndPrint(routes, travelDate, purchaseMode);

    } catch (Exception e) {
      System.out.println("Error processing request: " + e.getMessage() + "\n");
    }
  }

  private List<Route> findAllRoutes(String startStation, String endStation,
      LocalDate date, LocalTime earliestDep, LocalTime latestArr) {

    List<Route> routes = new ArrayList<>();
    String dayCode = translateDayOfWeek(date.getDayOfWeek());
    Set<String> visitedTrains = new HashSet<>();
    Set<String> visitedStations = new HashSet<>();
    Queue<RouteNode> toExplore = new LinkedList<>();
    Set<String> addedRoutes = new HashSet<>();

    // Initialize with starting stations
    try {
      for (RailComponent trainComponent : repository.getTimeTable().getChildren()) {
        Train train = (Train) trainComponent;
        RouteNode startNode = findStartingNode(train, startStation, earliestDep, dayCode);
        if (startNode != null) {
          toExplore.add(startNode);
          visitedStations.add(startStation);
        }
      }
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }

    while (!toExplore.isEmpty()) {
      RouteNode current = toExplore.poll();

      if (current.station.getName().equals(endStation)) {
        if (current.arrivalTime.isBefore(latestArr)) {
          Route route = buildRoute(current);
          String routeKey = buildRouteKey(route);
          if (!addedRoutes.contains(routeKey)) {
            routes.add(route);
            addedRoutes.add(routeKey);
          }
        }
        continue;
      }

      List<RouteNode> nextNodes = findNextNodes(current, endStation,
          latestArr, dayCode, visitedTrains, visitedStations);
      toExplore.addAll(nextNodes);
    }

    return routes;
  }

  private String buildRouteKey(Route route) {
    return route.segments.stream()
        .map(s -> s.trainCode + s.startStation + s.endStation)
        .collect(Collectors.joining("|"));
  }

  private RouteNode findStartingNode(Train train, String startStation,
      LocalTime earliestDep, String dayCode) {

    for (RailComponent stageComponent : train.getChildren()) {
      Stage stage = (Stage) stageComponent;
      if (!stage.getDays().contains(dayCode))
        continue;

      for (RailComponent stationComponent : stage.getChildren()) {
        Station station = (Station) stationComponent;
        if (station.getName().equals(startStation)) {
          LocalTime departureTime = LocalTime.parse(station.getDepartureTime(), TIME_FORMATTER);
          if (departureTime.isAfter(earliestDep)) {
            return new RouteNode(station, departureTime, train, null, 0.0);
          }
        }
      }
    }
    return null;
  }

  private List<RouteNode> findNextNodes(RouteNode current, String endStation,
      LocalTime latestArr, String dayCode, Set<String> visitedTrains, Set<String> visitedStations) {

    List<RouteNode> nextNodes = new ArrayList<>();

    // Continue on current train to its final destination
    nextNodes.addAll(findNextStationsOnTrain(current, endStation, latestArr, dayCode));

    // Find connections to other trains
    nextNodes.addAll(findConnections(current, endStation, latestArr, dayCode, visitedTrains, visitedStations));

    return nextNodes;
  }

  private List<RouteNode> findNextStationsOnTrain(RouteNode current, String endStation,
      LocalTime latestArr, String dayCode) {

    List<RouteNode> nextNodes = new ArrayList<>();
    Station finalStation = findFinalReachableStation(current.train, current.station, endStation, latestArr, dayCode);

    if (finalStation != null) {
      nextNodes.add(new RouteNode(finalStation,
          LocalTime.parse(finalStation.getDepartureTime(), TIME_FORMATTER),
          current.train, current, calculateDistance(current.station, finalStation)));
    }

    return nextNodes;
  }

  private double calculateDistance(Station from, Station to) {
    double distance = 0;
    boolean counting = false;

    try {
      for (RailComponent trainComponent : repository.getTimeTable().getChildren()) {
        Train train = (Train) trainComponent;
        for (RailComponent stageComponent : train.getChildren()) {
          Stage stage = (Stage) stageComponent;
          for (RailComponent stationComponent : stage.getChildren()) {
            Station station = (Station) stationComponent;

            if (station == from) {
              counting = true;
              continue;
            }

            if (counting) {
              distance += station.getDistFromPrevStation();
            }

            if (station == to) {
              return distance;
            }
          }
        }
      }
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
    return distance;
  }

  private Station findFinalReachableStation(Train train, Station fromStation,
      String endStation, LocalTime latestArr, String dayCode) {

    boolean foundStart = false;
    Station finalStation = null;

    for (RailComponent stageComponent : train.getChildren()) {
      Stage stage = (Stage) stageComponent;
      if (!stage.getDays().contains(dayCode))
        continue;

      for (RailComponent stationComponent : stage.getChildren()) {
        Station station = (Station) stationComponent;

        if (station == fromStation) {
          foundStart = true;
          continue;
        }

        if (foundStart) {
          LocalTime time = LocalTime.parse(station.getDepartureTime(), TIME_FORMATTER);
          if (time.isBefore(latestArr)) {
            finalStation = station;
          }
          if (station.getName().equals(endStation)) {
            return finalStation;
          }
        }
      }
    }
    return finalStation;
  }

  private List<RouteNode> findConnections(RouteNode current, String endStation,
      LocalTime latestArr, String dayCode, Set<String> visitedTrains, Set<String> visitedStations) {

    List<RouteNode> connections = new ArrayList<>();

    try {
      for (RailComponent trainComponent : repository.getTimeTable().getChildren()) {
        Train nextTrain = (Train) trainComponent;

        if (visitedTrains.contains(nextTrain.getCode()))
          continue;

        for (RailComponent stageComponent : nextTrain.getChildren()) {
          Stage stage = (Stage) stageComponent;
          if (!stage.getDays().contains(dayCode))
            continue;

          for (RailComponent stationComponent : stage.getChildren()) {
            Station station = (Station) stationComponent;

            if (station.getName().equals(current.station.getName()) &&
                !visitedStations.contains(station.getName())) {

              LocalTime departureTime = LocalTime.parse(station.getDepartureTime(), TIME_FORMATTER);
              if (departureTime.isAfter(current.arrivalTime) && departureTime.isBefore(latestArr)) {
                visitedTrains.add(nextTrain.getCode());
                visitedStations.add(station.getName());
                connections.add(new RouteNode(station, departureTime, nextTrain,
                    current, current.distanceSoFar));
              }
            }
          }
        }
      }
    } catch (Exception e) {
      // TODO Auto-generated catch block
      e.printStackTrace();
    }
    return connections;
  }

  private Route buildRoute(RouteNode endNode) {
    Route route = new Route();
    List<RouteNode> nodes = new ArrayList<>();

    RouteNode current = endNode;
    while (current != null) {
      nodes.add(0, current);
      current = current.previousNode;
    }

    int segmentStart = 0;
    for (int i = 1; i < nodes.size(); i++) {
      if (i == nodes.size() - 1 || nodes.get(i).train != nodes.get(i + 1).train) {
        RouteNode start = nodes.get(segmentStart);
        RouteNode end = nodes.get(i);

        route.addSegment(new Route.TrainSegment(
            start.train.getCode(),
            start.station.getName(),
            end.station.getName(),
            start.arrivalTime.toString(),
            end.arrivalTime.toString(),
            getTrainType(start.train),
            end.distanceSoFar - start.distanceSoFar));
        segmentStart = i;
      }
    }

    return route;
  }

  private String getTrainType(Train train) {
    for (RailComponent stage : train.getChildren()) {
      return ((Stage) stage).getTrainType();
    }
    return "N"; // Default to regular
  }

  private class RouteNode {
    Station station;
    LocalTime arrivalTime;
    Train train;
    RouteNode previousNode;
    double distanceSoFar;

    RouteNode(Station station, LocalTime arrivalTime, Train train,
        RouteNode previousNode, double distanceSoFar) {
      this.station = station;
      this.arrivalTime = arrivalTime;
      this.train = train;
      this.previousNode = previousNode;
      this.distanceSoFar = distanceSoFar;
    }
  }

  private void calculatePricesAndPrint(List<Route> routes, LocalDate date, String purchaseMode) {
    boolean isWeekend = isWeekend(date.getDayOfWeek());

    for (Route route : routes) {
      calculateRoutePrice(route, isWeekend, purchaseMode);
    }

    // Sort routes by final price
    routes.sort(Comparator.comparingDouble(r -> r.finalPrice));

    // Print routes
    for (int i = 0; i < routes.size(); i++) {
      Route route = routes.get(i);
      printRoute(i + 1, route, isWeekend, purchaseMode);
    }

    System.out.println();
  }

  private void printRoute(int routeNum, Route route, boolean isWeekend, String purchaseMode) {
    System.out.printf("\nRoute %d:\n", routeNum);
    System.out.println("---------");

    for (Route.TrainSegment segment : route.segments) {
      System.out.printf("Train %s: %s (%s) → %s (%s)\n",
          segment.trainCode,
          segment.startStation, segment.departureTime,
          segment.endStation, segment.arrivalTime);
    }

    System.out.printf("\nTotal distance: %.1f km\n", route.totalDistance);
    System.out.printf("Base price: %.2f €\n", route.basePrice);

    if (isWeekend) {
      System.out.printf("Weekend discount: -%.2f%%\n", repository.getWeekendDiscount());
    }
    if (purchaseMode.equalsIgnoreCase("WM")) {
      System.out.printf("Web/Mobile discount: -%.2f%%\n", repository.getWebAppDiscount());
    } else if (purchaseMode.equalsIgnoreCase("V")) {
      System.out.printf("On-board purchase increase: +%.2f%%\n", repository.getTrainIncrease());
    }

    System.out.printf("Final price: %.2f €\n", route.finalPrice);
    System.out.println("---------");
  }

  private void calculateRoutePrice(Route route, boolean isWeekend, String purchaseMode) {
    // Calculate base price for each segment based on train type
    double totalBasePrice = 0;
    for (Route.TrainSegment segment : route.segments) {
      double pricePerKm = switch (segment.trainType) {
        case "U" -> repository.getPriceAccelKm();
        case "B" -> repository.getPriceExpressKm();
        default -> repository.getPriceRegularKm();
      };
      totalBasePrice += segment.distance * pricePerKm;
    }

    route.basePrice = totalBasePrice;
    route.finalPrice = totalBasePrice;

    // Apply discounts/increases
    if (isWeekend) {
      route.finalPrice = new DiscountStrategy(repository.getWeekendDiscount())
          .calculatePrice(route.finalPrice);
    }

    // Apply purchase mode adjustments
    switch (purchaseMode.toUpperCase()) {
      case "WM" -> route.finalPrice = new DiscountStrategy(repository.getWebAppDiscount())
          .calculatePrice(route.finalPrice);
      case "V" -> route.finalPrice = new IncreaseStrategy(repository.getTrainIncrease())
          .calculatePrice(route.finalPrice);
    }
  }

  private boolean isWeekend(DayOfWeek day) {
    return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
  }

  private boolean validateCommand(String[] parts) {
    if (!parts[0].equalsIgnoreCase("UKP2S")) {
      handleNext(parts);
      return false;
    }
    if (parts.length != 2) {
      printInvalidFormat();
      return false;
    }
    return true;
  }

  private String[] parseArgs(String input) {
    String[] args = input.split(" - ");
    if (args.length != 6) {
      printInvalidFormat();
      return null;
    }
    for (int i = 0; i < args.length; i++) {
      args[i] = args[i].strip();
    }
    return args;
  }

  private boolean validatePurchaseMode(String mode) {
    if (!mode.equalsIgnoreCase("WM") && !mode.equalsIgnoreCase("V") && !mode.equalsIgnoreCase("B")) {
      printInvalidFormat();
      return false;
    }
    return true;
  }

  private String translateDayOfWeek(DayOfWeek day) {
    return switch (day) {
      case MONDAY -> "Po";
      case TUESDAY -> "U";
      case WEDNESDAY -> "Sr";
      case THURSDAY -> "Č";
      case FRIDAY -> "Pe";
      case SATURDAY -> "Su";
      case SUNDAY -> "N";
    };
  }

  private static class Route {
    List<TrainSegment> segments = new ArrayList<>();
    double totalDistance = 0;
    double basePrice = 0;
    double finalPrice = 0;

    Route() {
    }

    void addSegment(TrainSegment segment) {
      segments.add(segment);
      totalDistance += segment.distance;
    }

    static class TrainSegment {
      String trainCode;
      String startStation;
      String endStation;
      String departureTime;
      String arrivalTime;
      String trainType;
      double distance;

      TrainSegment(String trainCode, String startStation, String endStation,
          String departureTime, String arrivalTime, String trainType, double distance) {
        this.trainCode = trainCode;
        this.startStation = startStation;
        this.endStation = endStation;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.trainType = trainType;
        this.distance = distance;
      }
    }
  }
}