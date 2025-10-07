package data;

import java.util.List;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
import java.util.HashMap;

import builders.CompositionConcreteBuilder;
import builders.CompositionDirector;
import builders.RailwayConcreteBuilder;
import builders.RailwayDirector;
import factories.VehicleCreator;
import factories.VehicleConcreteCreator;
import models.Station;
import models.Vehicle;
import models.Train;
import models.Railway;
import models.Stage;
import models.TimeTable;
import client.Colors;

public class DataLoader {
  private static DataLoader instance;
  private Repository repository;
  private RailwayDirector railwayDirector;
  private VehicleCreator vehicleCreator;
  private CompositionDirector compositionDirector;
  private int totalErrors = 0;

  private DataLoader(Repository repo) {
    repository = repo;
    vehicleCreator = new VehicleConcreteCreator();
    railwayDirector = new RailwayDirector(new RailwayConcreteBuilder());
    compositionDirector = new CompositionDirector(new CompositionConcreteBuilder());
  }

  public static DataLoader getInstance(Repository repo) {
    if (instance == null) {
      instance = new DataLoader(repo);
    }
    return instance;
  }

  public void loadData(List<String> filePaths) {
    int err = loadStations(filePaths.get(0));
    loadRailways(filePaths.get(0), err);
    loadVehicles(filePaths.get(1));
    loadCompositions(filePaths.get(2));
    loadDays(filePaths.get(4));
    loadTimeTable(filePaths.get(3));

    if (totalErrors > 0)
      System.out.println("Total errors: " + totalErrors + "\n");
  }

  private List<List<String>> parseCSV(String filePath) {
    List<List<String>> records = new ArrayList<>();
    int rowNum = 0;
    try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
      String line;
      while ((line = br.readLine()) != null) {
        List<String> fields = Arrays.asList(line.split(";", -1));
        if (rowNum > 0)
          records.add(fields);
        rowNum++;
      }
    } catch (IOException e) {
      System.out.println("Error reading file: " + e.getMessage());
    }
    return records;
  }

  private int loadStations(String filePath) {
    List<List<String>> stationData = parseCSV(filePath);
    int currentErrors = 0;
    int rowNum = 1;
    System.out.println("Loading stations...");

    for (List<String> data : stationData) {
      rowNum++;

      if (data.stream().allMatch(String::isEmpty) || data.get(0).startsWith("#"))
        continue;

      if (data.size() < 15 || data.size() > 17) {
        currentErrors++;
        totalErrors++;
        System.out.println(Colors.ANSI_RED + "\tERROR " + currentErrors + Colors.ANSI_RESET + " (" + totalErrors +
            " total): Row " + rowNum + ", found " + data.size() + " field(s), expected 15-17. Skipping.");
        continue;
      }

      String msg = validateStationData(data);
      if (msg != "") {
        currentErrors++;
        totalErrors++;
        System.out.println(Colors.ANSI_RED + "\tERROR " + currentErrors + Colors.ANSI_RESET + " (" + totalErrors +
            " total): Row " + rowNum + ", " + msg + ". Skipping.");
        continue;
      }

      boolean passengerHandling = data.get(4).strip() == "DA" ? true : false;
      boolean freightHandling = data.get(5).strip() == "DA" ? true : false;
      int t1 = data.get(14).isEmpty() ? -1 : Integer.parseInt(data.get(14).replaceAll(",", "."));
      int t2 = data.get(15).isEmpty() ? -1 : Integer.parseInt(data.get(15).replaceAll(",", "."));
      int t3 = data.get(16).isEmpty() ? -1 : Integer.parseInt(data.get(16).replaceAll(",", "."));

      Station s = new Station(data.get(0), data.get(1), data.get(2), data.get(3), passengerHandling,
          freightHandling, data.get(6), Integer.parseInt(data.get(7)), data.get(8), Integer.parseInt(data.get(9)),
          Double.parseDouble(data.get(10).replaceAll(",", ".")), Double.parseDouble(data.get(11).replaceAll(",", ".")),
          data.get(12), Double.parseDouble(data.get(13).replaceAll(",", ".")), t1, t2, t3);

      repository.addStation(s);
    }
    return currentErrors;
  }

  private String validateStationData(List<String> data) {
    if (!data.get(1).matches("^[\\p{L}]\\d{3}$"))
      return "invalid station code '" + data.get(1) + "'";
    else if (!data.get(2).matches("^(kol.|staj.)$"))
      return "invalid station type '" + data.get(2) + "'";
    else if (!data.get(3).matches("^(O|Z)$"))
      return "invalid station status '" + data.get(3) + "'";
    else if (!data.get(4).matches("^(DA|NE)$"))
      return "invalid passenger handling '" + data.get(4) + "'";
    else if (!data.get(5).matches("^(DA|NE)$"))
      return "invalid freight handling '" + data.get(5) + "'";
    else if (!data.get(6).matches("^(M|L|R)$"))
      return "invalid railway category '" + data.get(6) + "'";
    else if (!data.get(7).matches("^\\d$"))
      return "invalid number of platforms '" + data.get(7) + "'";
    else if (!data.get(8).matches("^(E|K)$"))
      return "invalid railway type '" + data.get(8) + "'";
    else if (!data.get(9).matches("^\\d$"))
      return "invalid number of tracks '" + data.get(9) + "'";
    else if (!data.get(10).matches("^\\d+(?:[.,]\\d+)?$"))
      return "invalid load limit per axle '" + data.get(10) + "'";
    else if (!data.get(11).matches("^\\d+(?:[.,]\\d+)?$"))
      return "invalid load limit per meter '" + data.get(11) + "'";
    else if (!data.get(12).matches("^(I|K|T|Z)$"))
      return "invalid railway status '" + data.get(12) + "'";
    else if (!data.get(13).matches("^\\d+(?:[,]\\d+)?$"))
      return "invalid distance '" + data.get(13) + "'";
    else if (!data.get(14).matches("^\\d+(?:[,]\\d+)?$") || data.get(14).isEmpty())
      return "invalid regular train time '" + data.get(14) + "'";
    else if (!data.get(15).isEmpty() && !data.get(15).matches("^\\d+(?:[.,]\\d+)?$"))
      return "invalid accelerated train time '" + data.get(15) + "'";
    else if (!data.get(16).isEmpty() && !data.get(16).matches("^\\d+(?:[.,]\\d+)?$"))
      return "invalid express train time '" + data.get(16) + "'";

    return "";
  }

  public void loadVehicles(String filePath) {
    List<List<String>> vehicleData = parseCSV(filePath);
    int currentErrors = 0;
    int rowNum = 1;
    System.out.println("Loading vehicles...");

    for (List<String> data : vehicleData) {
      rowNum++;
      if (data.stream().allMatch(String::isEmpty) || data.get(0).startsWith("#"))
        continue;

      if (data.size() != 18) {
        currentErrors++;
        totalErrors++;
        System.out.println(Colors.ANSI_RED + "\tERROR " + currentErrors + Colors.ANSI_RESET + " (" + totalErrors +
            " total): Row " + rowNum + ", found " + data.size() + " field(s), expected 18. Skipping.");
        continue;
      }

      String msg = validateVehicleData(data);
      if (msg != "") {
        currentErrors++;
        totalErrors++;
        System.out.println(Colors.ANSI_RED + "\tERROR " + currentErrors + Colors.ANSI_RESET + " (" + totalErrors +
            " total): Row " + rowNum + ", " + msg + ". Skipping.");
        continue;
      }

      Vehicle v = vehicleCreator.createVehicle(data.get(0), data.get(1), data.get(2), Integer.parseInt(data.get(3)),
          data.get(4), data.get(5), data.get(6), Double.parseDouble(data.get(7).replaceAll(",", ".")),
          Double.parseDouble(data.get(8).replaceAll(",", ".")), Integer.parseInt(data.get(9)),
          Integer.parseInt(data.get(10)), Integer.parseInt(data.get(11)), Integer.parseInt(data.get(12)),
          Integer.parseInt(data.get(13)), Double.parseDouble(data.get(14).replaceAll(",", ".")),
          Double.parseDouble(data.get(15).replaceAll(",", ".")),
          Double.parseDouble(data.get(16).replaceAll(",", ".")), data.get(17));

      repository.addVehicle(v);
    }
    System.out.println(Colors.ANSI_GREEN + "\tDone.\n" + Colors.ANSI_RESET);
  }

  private String validateVehicleData(List<String> data) {
    if (!data.get(0).matches("^[A-Za-z]+\\d*-?\\d+$"))
      return "invalid vehicle code '" + data.get(0) + "'";
    else if (!data.get(3).matches("^(19[0-9]{2}|20[0-1][0-9]|202[0-4])$"))
      return "invalid vehicle year '" + data.get(3) + "'";
    else if (!data.get(4).matches("^(PSVPVK|PSVP|PSBP)$"))
      return "invalid purpose '" + data.get(4) + "'";
    else if (!data.get(5).matches("^(N|P|TA|TK|TRS|TTS)$"))
      return "invalid cargo type '" + data.get(5) + "'";
    else if (!data.get(6).matches("^(N|E|D)$"))
      return "invalid power type '" + data.get(6) + "'";
    else if (!data.get(7).matches("^\\d+(?:[.,]\\d+)?$"))
      return "invalid max speed '" + data.get(7) + "'";
    else if (!data.get(8).matches("^(\\d+(?:[.,]\\d+)?)|(-1)$"))
      return "invalid max power '" + data.get(8) + "'";
    else if (!data.get(9).matches("^\\d+$"))
      return "invalid seating capacity '" + data.get(9) + "'";
    else if (!data.get(10).matches("^\\d+$"))
      return "invalid standing capacity '" + data.get(10) + "'";
    else if (!data.get(11).matches("^\\d+$"))
      return "invalid bike capacity '" + data.get(11) + "'";
    else if (!data.get(12).matches("^\\d+$"))
      return "invalid bed capacity '" + data.get(12) + "'";
    else if (!data.get(13).matches("^\\d+$"))
      return "invalid car capacity '" + data.get(13) + "'";
    else if (!data.get(14).matches("^\\d+(?:[.,]\\d+)?$"))
      return "invalid load capacity '" + data.get(14) + "'";
    else if (!data.get(15).matches("^\\d+(?:[.,]\\d+)?$"))
      return "invalid surface area '" + data.get(15) + "'";
    else if (!data.get(16).matches("^\\d+(?:[.,]\\d+)?$"))
      return "invalid volume '" + data.get(16) + "'";
    else if (!data.get(17).matches("^(I|K)$"))
      return "invalid vehicle status '" + data.get(17) + "'";

    return "";
  }

  private void loadRailways(String filePath, int currentErrors) {
    List<Station> stations = new ArrayList<>();
    try {
      stations = repository.getStations();
    } catch (Exception e) {
      System.out.println(e.getMessage());
    }

    Map<String, List<Station>> railwayGroups = new HashMap<>();
    for (Station station : stations) {
      railwayGroups.computeIfAbsent(station.getRailwayCode(), k -> new ArrayList<>()).add(station);
    }

    for (Map.Entry<String, List<Station>> entry : railwayGroups.entrySet()) {
      try {
        Railway r = railwayDirector.constructRailway(entry.getKey(), entry.getValue());
        r.recalculateOperational();
        repository.addRailway(r);
      } catch (Exception e) {
        currentErrors++;
        totalErrors++;
        System.out.println(Colors.ANSI_RED + "\tERROR " + currentErrors + Colors.ANSI_RESET +
            " (" + totalErrors + " total): " + e.getMessage());
      }
    }

    System.out.println(Colors.ANSI_GREEN + "\tDone.\n" + Colors.ANSI_RESET);
  }

  public void loadCompositions(String filePath) {
    List<List<String>> compositionData = parseCSV(filePath);
    int currentErrors = 0;
    int rowNum = 1;
    String prevCode = "";
    List<Vehicle> vehicles = new ArrayList<Vehicle>();
    List<String> roles = new ArrayList<String>();
    compositionData.add(new ArrayList<String>(Arrays.asList("EOF", "", "")));
    System.out.println("Loading compositions...");

    for (List<String> data : compositionData) {
      rowNum++;
      if (data.stream().allMatch(String::isEmpty) || data.get(0).startsWith("#"))
        continue;

      if (data.size() != 3) {
        currentErrors++;
        totalErrors++;
        System.out.println(Colors.ANSI_RED + "\tERROR " + currentErrors + Colors.ANSI_RESET + " (" + totalErrors +
            " total): Row " + rowNum + ", found " + data.size() + " field(s), expected 3. Skipping.");
        continue;
      }

      if (prevCode == "")
        prevCode = data.get(0);

      if (data.get(0) != "EOF" && !data.get(2).matches("^(P|V)$")) {
        currentErrors++;
        totalErrors++;
        System.out.println(Colors.ANSI_RED + "\tERROR " + currentErrors + Colors.ANSI_RESET + " (" + totalErrors +
            " total): Row " + rowNum + ", invalid vehicle role '" + data.get(2) + "'. Skipping.");
        continue;
      }

      String code = data.get(0);

      if (!code.equals(prevCode)) {
        try {
          repository.addComposition(compositionDirector.constructComposition(prevCode, vehicles, roles));
        } catch (Exception e) {
          currentErrors++;
          totalErrors++;
          System.out.println(Colors.ANSI_RED + "\tERROR " + currentErrors + Colors.ANSI_RESET + " (" + totalErrors +
              " total): Row " + rowNum + ", " + e.getMessage());
        }

        prevCode = code;
        vehicles.clear();
        roles.clear();
      }

      if (code == "EOF")
        break;

      try {
        vehicles.add(repository.getVehicle(data.get(1)));
        roles.add(data.get(2));
      } catch (Exception e) {
        currentErrors++;
        totalErrors++;
        System.out.println(Colors.ANSI_RED + "\tERROR " + currentErrors + Colors.ANSI_RESET + " (" + totalErrors +
            " total): Row " + rowNum + ", " + e.getMessage() + " for composition '" + code + "'. Skipping.");
      }
    }
    System.out.println(Colors.ANSI_GREEN + "\tDone.\n" + Colors.ANSI_RESET);
  }

  public void loadDays(String filePath) {
    List<List<String>> dayTypeData = parseCSV(filePath);
    int currentErrors = 0;
    int rowNum = 1;
    System.out.println("Loading days...");

    for (List<String> data : dayTypeData) {
      rowNum++;
      if (data.stream().allMatch(String::isEmpty) || data.get(0).startsWith("#"))
        continue;

      if (data.size() != 2) {
        currentErrors++;
        totalErrors++;
        System.out.println(Colors.ANSI_RED + "\tERROR " + currentErrors + Colors.ANSI_RESET + " (" + totalErrors +
            " total): Row " + rowNum + ", found " + data.size() + " field(s), expected 2. Skipping.");
        continue;
      }

      String msg = validateScheduleData(data);
      if (msg != "") {
        currentErrors++;
        totalErrors++;
        System.out.println(Colors.ANSI_RED + "\tERROR " + currentErrors + Colors.ANSI_RESET + " (" + totalErrors +
            " total): Row " + rowNum + ", " + msg + ". Skipping.");
        continue;
      }

      repository.addDays(Integer.parseInt(data.get(0)), data.get(1));
    }
    System.out.println(Colors.ANSI_GREEN + "\tDone.\n" + Colors.ANSI_RESET);
  }

  private String validateScheduleData(List<String> data) {
    if (!data.get(0).matches("^\\d+$"))
      return "invalid schedule code '" + data.get(0) + "'";
    else if (!data.get(1).matches("^((Po)?(U)?(Sr)?(Č)?(Pe)?(Su)?(N)?)$"))
      return "invalid schedule '" + data.get(1) + "'";
    return "";
  }

  public void loadTimeTable(String filePath) {
    List<List<String>> timeTableData = parseCSV(filePath);
    Map<String, List<List<String>>> trainRows = new HashMap<String, List<List<String>>>();
    int currentErrors = 0;
    int rowNum = 1;
    System.out.println("Loading time table...");

    for (List<String> data : timeTableData) {
      rowNum++;
      if (data.stream().allMatch(String::isEmpty) || data.get(0).startsWith("#"))
        continue;

      if (data.size() < 4 || data.size() > 9) {
        currentErrors++;
        totalErrors++;
        System.out.println(Colors.ANSI_RED + "\tERROR " + currentErrors + Colors.ANSI_RESET + " (" + totalErrors +
            " total): Row " + rowNum + ", found " + data.size() + " field(s), expected 5-9. Skipping.");
        continue;
      }

      String msg = validateTimeTableData(data);
      if (msg != "") {
        currentErrors++;
        totalErrors++;
        System.out.println(Colors.ANSI_RED + "\tERROR " + currentErrors + Colors.ANSI_RESET + " (" + totalErrors +
            " total): Row " + rowNum + ", " + msg + ". Skipping.");
        continue;
      }

      trainRows.computeIfAbsent(data.get(4), k -> new ArrayList<>()).add(data);
    }

    TimeTable tt = new TimeTable("Timetable");

    for (Map.Entry<String, List<List<String>>> entry : trainRows.entrySet()) {
      Train train = new Train(entry.getKey());
      List<Stage> stages = new ArrayList<Stage>();

      for (List<String> row : entry.getValue()) {
        List<Station> stations;
        String days = row.get(8).isEmpty() ? "PoUSrČPeSuN" : repository.getDays(row.get(8));
        String trainType = row.get(5).isEmpty() ? "N" : row.get(5);
        Stage stage = new Stage(row.get(0), trainType, row.get(6), row.get(7), days);

        try {
          stations = repository.getStationsForRailway(row.get(0), row.get(1), row.get(2), row.get(3));
        } catch (Exception e) {
          currentErrors++;
          totalErrors++;
          System.out.println(Colors.ANSI_RED + "\tERROR " + currentErrors + Colors.ANSI_RESET + " (" + totalErrors +
              " total): Row " + rowNum + ", " + e.getMessage() + ". Skipping.");
          continue;
        }
        for (Station station : stations)
          if (!stage.add(station))
            continue;

        stages.add(stage);
      }
      
      boolean addTrain = true;
      
      DateTimeFormatter formatter = DateTimeFormatter.ofPattern("H:mm");
      stages.sort((s1, s2) -> {
          LocalTime t1 = LocalTime.parse(s1.getDepartureTime(), formatter);
          LocalTime t2 = LocalTime.parse(s2.getDepartureTime(), formatter);
          return t1.compareTo(t2);
      });
      
      for (Stage stage : stages) {
        if (!train.add(stage)) {
          currentErrors++;
          totalErrors++;
          System.out.println(Colors.ANSI_RED + "\tERROR " + currentErrors + Colors.ANSI_RESET + " (" + totalErrors +
              " total): Station/time/type discrepancy for stage '" + stage.getCode() + "' in train '" + train.getCode()
              + "'. Skipping.");
          addTrain = false;
          break;
        }
      }

      if (addTrain)
        tt.add(train);
    }
    System.out.println(Colors.ANSI_GREEN + "\tDone.\n" + Colors.ANSI_RESET);
    repository.addTimeTable(tt);
    tt.sort();
  }

  private String validateTimeTableData(List<String> data) {
    if (!data.get(0).matches("^[\\p{L}]\\d{3}$"))
      return "invalid rail code '" + data.get(0) + "'";
    else if (!data.get(1).matches("^(O|N)?$"))
      return "invalid schedule '" + data.get(1) + "'";
    else if (!data.get(5).matches("^(U|B)?$"))
      return "invalid train type '" + data.get(5) + "'";
    else if (!data.get(6).matches("^(?:[01]?\\d|2[0-9]):[0-5]\\d$"))
      return "invalid departure time '" + data.get(6) + "'";
    else if (!data.get(7).matches("^\\d{1,3}:[0-5]\\d$"))
      return "invalid duration '" + data.get(7) + "'";
    else if (!data.get(8).matches("^(\\d+)?$"))
      return "invalid schedule code '" + data.get(8) + "'";

    return "";
  }
}