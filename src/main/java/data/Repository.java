package data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import memento.TicketMemento;
import models.TimeTable;
import models.Composition;
import models.Railway;
import models.Station;
import models.Ticket;
import models.Vehicle;
import models.User;
import models.Train;

public class Repository {
  private Algorithm algo;
  private List<Station> stations;
  private Map<Station, List<Station>> graph;
  private Map<String, Railway> railways;
  private Map<String, Vehicle> vehicles;
  private Map<String, Composition> compositions;
  private Map<Integer, String> days;
  private Map<Integer, User> users;
  private Map<Integer, TicketMemento> ticketMementos = new HashMap<>();
  private double weekendDiscount = 20;
  private double webAppDiscount = 10;
  private double trainIncrease = 10;
  private double priceRegularKm = 0.1;
  private double priceAccelKm = 0.12;
  private double priceExpressKm = 0.15;
  private TimeTable timeTable;

  public Repository() {
    stations = new ArrayList<>();
    graph = new HashMap<>();
    railways = new HashMap<>();
    vehicles = new HashMap<>();
    compositions = new HashMap<>();
    days = new HashMap<>();
    users = new HashMap<>();
    algo = new Algorithm();
  }

  public void updatePricing(double priceRegularKm, double priceAccelKm, double priceExpressKm, double weekendDiscount,
      double webAppDiscount, double trainIncrease) {
    this.priceRegularKm = priceRegularKm;
    this.priceAccelKm = priceAccelKm;
    this.priceExpressKm = priceExpressKm;
    this.weekendDiscount = weekendDiscount;
    this.webAppDiscount = webAppDiscount;
    this.trainIncrease = trainIncrease;
  }

  public double getPriceRegularKm() {
    return priceRegularKm;
  }

  public double getPriceAccelKm() {
    return priceAccelKm;
  }

  public double getPriceExpressKm() {
    return priceExpressKm;
  }

  public double getWeekendDiscount() {
    return weekendDiscount;
  }

  public double getWebAppDiscount() {
    return webAppDiscount;
  }

  public double getTrainIncrease() {
    return trainIncrease;
  }

  public void saveTicket(Ticket ticket) {
    ticketMementos.put(ticketMementos.size() + 1, ticket.createMemento());
  }

  public TicketMemento getTicketMemento(int index) throws Exception {
    if (!ticketMementos.containsKey(index))
      throw new Exception("Ticket not found.\n");
    return ticketMementos.get(index);
  }

  public List<TicketMemento> getTicketMementos() throws Exception {
    if (ticketMementos.isEmpty())
      throw new Exception("No tickets purchased.\n");
    return new ArrayList<>(ticketMementos.values());
  }

  public User getUser(String fullName) throws Exception {
    for (User user : users.values()) {
      if (user.getFullName().equalsIgnoreCase(fullName))
        return user;
    }
    throw new Exception("User '" + fullName + "' not found.\n");
  }

  public List<User> getUsers() throws Exception {
    if (users.isEmpty())
      throw new Exception("No users loaded.\n");
    return new ArrayList<>(users.values());
  }

  public String getDays(String id) {
    return days.get(Integer.parseInt(id));
  }

  public List<Station> getStationsForRailway(String code, String order) throws Exception {
    if (!railways.containsKey(code))
      throw new Exception("Railway not found.\n");

    if (order.equals("N"))
      return railways.get(code).getStations();

    return railways.get(code).getStations(true);
  }

  public List<Station> getStationsForRailway(String code, String order, String start, String end) throws Exception {
    if (!railways.containsKey(code))
      throw new Exception("Railway not found.\n");

    List<Station> stations = new ArrayList<Station>();

    if (order.equals("N"))
      stations = railways.get(code).getStations(start, end, false);
    else
      stations = railways.get(code).getStations(end, start, true);

    return stations;
  }

  public Map<String, Railway> getRailways() throws Exception {
    if (railways.isEmpty())
      throw new Exception("No railways loaded.\n");
    return railways;
  }

  public Railway getRailway(String code) throws Exception {
    if (!railways.containsKey(code))
      throw new Exception("Railway '" + code + "' not found.\n");
    return railways.get(code);
  }

  public List<Station> getStations() throws Exception {
    if (stations.isEmpty())
      throw new Exception("No stations loaded.\n");
    return stations;
  }

  public List<Station> getStation(String name) throws Exception {
    List<Station> stationList = new ArrayList<>();
    for (Station station : stations) {
      if (station.getName().equalsIgnoreCase(name)) {
        stationList.add(station);
      }
    }
    if (stationList.isEmpty())
      throw new Exception("Station '" + name + "' not found.");
    return stationList;
  }

  public Station getStation(String name, String railwayCode) throws Exception {
    for (Station station : stations) {
      if (station.getName().equalsIgnoreCase(name) && station.getRailwayCode().equalsIgnoreCase(railwayCode)) {
        return station;
      }
    }
    throw new Exception("Station '" + name + "' not found.\n");
  }

  public Composition getComposition(String code) throws Exception {
    if (!compositions.containsKey(code))
      throw new Exception("Composition '" + code + "' not found.\n");
    return compositions.get(code);
  }

  public Vehicle getVehicle(String code) throws Exception {
    if (!vehicles.containsKey(code))
      throw new Exception("vehicle '" + code + "'' not found");
    return vehicles.get(code);
  }

  public TimeTable getTimeTable() throws Exception {
    if (timeTable == null)
      throw new Exception("No timetable loaded.\n");
    return timeTable;
  }

  public Train getTrain(String code) throws Exception {
    Train t = timeTable.getTrain(code);
    if (t == null)
      throw new Exception("Train '" + code + "' not found.\n");
    return t;
  }

  public void addUser(User user) {
    users.put(user.getId(), user);
  }

  public void addStation(Station station) {
    stations.add(station);
  }

  public void addDays(int id, String name) {
    days.put(id, name);
  }

  public void addRailway(Railway railway) {
    railways.put(railway.getCode(), railway);

    List<Station> railwayStations = railway.getStations();
    for (int i = 0; i < railwayStations.size(); i++) {
      Station current = railwayStations.get(i);
      addStation(current);

      if (i < railwayStations.size() - 1) {
        Station next = railwayStations.get(i + 1);
        addStation(next);

        // Add connections between canonical Station objects
        Station canonicalCurrent = getCanonicalStation(current);
        Station canonicalNext = getCanonicalStation(next);

        graph.computeIfAbsent(canonicalCurrent, k -> new ArrayList<>()).add(canonicalNext);
        graph.computeIfAbsent(canonicalNext, k -> new ArrayList<>()).add(canonicalCurrent);
      }
    }
  }

  private Station getCanonicalStation(Station station) {
    // List<Station> duplicates = stations.get(station.getName());
    // return duplicates.get(0); // Always use the first instance as the canonical
    // one
    // find the station in List<Station> stations
    for (Station s : stations) {
      if (s.getName().equalsIgnoreCase(station.getName())) {
        return s;
      }
    }
    return null;
  }

  public void addVehicle(Vehicle vehicle) {
    vehicles.put(vehicle.getCode(), vehicle);
  }

  public void addComposition(Composition composition) {
    compositions.put(composition.getCode(), composition);
  }

  public void addTimeTable(TimeTable tt) {
    this.timeTable = tt;
  }

  public List<List<Station>> findConnectingPath(String startStationName, String endStationName) throws Exception {
    if (startStationName.equals(endStationName))
      throw new Exception("Start and end stations are the same.");

    Station startStation = getStation(startStationName).get(0);
    Station endStation = getStation(endStationName).get(0);
    // if (!stations.containsKey(startStationName))

    if (startStation == null)
      throw new Exception("Station '" + startStationName + "' not found.");
    if (endStation == null)
      throw new Exception("Station '" + endStationName + "' not found.");

    List<List<Station>> paths = algo.findAllPaths(graph, startStation, endStation);

    return paths;
  }

  private class Algorithm {
    public List<List<Station>> findAllPaths(Map<Station, List<Station>> graph, Station start, Station end) {
      List<List<Station>> allPaths = new ArrayList<>();
      Set<Station> visited = new HashSet<>();
      List<Station> currentPath = new ArrayList<>();

      dfsFindAllPaths(graph, start, end, visited, currentPath, allPaths);

      return allPaths;
    }

    private void dfsFindAllPaths(Map<Station, List<Station>> graph, Station current, Station end,
        Set<Station> visited, List<Station> currentPath,
        List<List<Station>> allPaths) {
      visited.add(current);
      currentPath.add(current);

      if (current.equals(end)) {
        allPaths.add(new ArrayList<>(currentPath)); // Found a path
      } else {
        for (Station neighbor : graph.getOrDefault(current, Collections.emptyList())) {
          if (!visited.contains(neighbor)) {
            dfsFindAllPaths(graph, neighbor, end, visited, currentPath, allPaths);
          }
        }
      }

      // Backtrack
      currentPath.remove(currentPath.size() - 1);
      visited.remove(current);
    }
  }

  public void setDelay(String trainId, String station, int delayMinutes) {
    Train train = timeTable.getTrain(trainId);
    if (train == null) {
      System.out.println("Train '" + trainId + "' not found.\n");
      return;
    }
    
    if (!train.setDelay(station, delayMinutes)) {
      System.out.println("Station '" + station + "' not found.\n");
      return;
    }
    System.out.println("Delay set.\n");
  }
}
