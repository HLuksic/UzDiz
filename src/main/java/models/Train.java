package models;

import composite.RailComposite;
import composite.visitor.TimeTableVisitor;
import composite.RailComponent;
import client.Colors;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class Train extends RailComposite {
  private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("[H:mm][HH:mm]");

  public Train(String code) {
    super(code);
  }

  @Override
  public void accept(TimeTableVisitor visitor) {
    visitor.visit(this);
  }

  public void simulateTrip(double timeCoefficient, String day, Scanner scanner) {
    System.out.println("Starting simulation, press 'x' to stop.\n");

    for (RailComponent stageC : children) {
      Stage stage = (Stage) stageC;

      if (!stage.getDays().contains(day))
        continue;

      System.out.println(stage.getCode());
      boolean firstStation = true;

      for (RailComponent stationC : stage.getChildren()) {
        Station station = (Station) stationC;

        try {
          int virtualTime = 0;

          if (station.getTimeFromPrevStationAccel() != -1) {
            virtualTime = station.getTimeFromPrevStationAccel();
          } else if (station.getTimeFromPrevStationExpress() != -1) {
            virtualTime = station.getTimeFromPrevStationExpress();
          } else {
            virtualTime = station.getTimeFromPrevStationRegular();
          }

          long realTimeToWait = (long) (virtualTime / timeCoefficient * 60000);
          double distance = station.getDistFromPrevStation();
          long updateInterval = 50;
          int totalSteps = (int) (realTimeToWait / updateInterval);

          for (int step = 0; step <= totalSteps; step++) {
            if (firstStation) {
              System.out.print("  " + station.getName());
              firstStation = false;
              break;
            }
            if (System.in.available() > 0) {
              String input = scanner.nextLine();
              if ("x".equalsIgnoreCase(input)) {
                System.out.println(Colors.ANSI_RED + "\nSimulation stopped by user.\n" + Colors.ANSI_RESET);
                return;
              }
            }
            double currentDistance = (distance * step) / totalSteps;
            printProgress(currentDistance, distance);
            System.out.print("  " + station.getName());
            Thread.sleep(updateInterval);
          }
          System.out.println(Colors.ANSI_GREEN + " ✓" + Colors.ANSI_RESET);
          notifyObservers("Train " + code + " is at " + station.getName());
          station.notifyObservers("Train " + code + " is at " + station.getName());
        } catch (InterruptedException | IOException e) {
          System.err.println("Simulation interrupted: " + e.getMessage());
          return;
        }
      }
    }

    System.out.println(Colors.ANSI_GREEN + "\nSimulation complete.\n" + Colors.ANSI_RESET);
  }

  private void printProgress(double currentDistance, double totalDistance) {
    int totalBars = 30;
    int completedBars = (int) ((currentDistance / totalDistance) * totalBars);
    StringBuilder progressBar = new StringBuilder("  [");

    for (int i = 0; i < totalBars; i++) {
      if (i < completedBars) {
        progressBar.append("~");
      } else {
        progressBar.append(" ");
      }
    }

    progressBar.append("] ");
    System.out.print("\r" + progressBar);
  }

  @Override
  public boolean add(RailComponent component) {
    if (children.isEmpty())
      return super.add(component);

    Stage lastStage = (Stage) this.getLastChild();
    Stage newStage = (Stage) component;
    Station lastStation = (Station) lastStage.getLastChild();
    Station newStation = (Station) newStage.getChild(0);
    LocalTime arr = LocalTime.parse(lastStage.getArrivalTime(), formatter);
    LocalTime dep = LocalTime.parse(newStage.getDepartureTime(), formatter);

    if (lastStation == null) {
      System.out.println("\tTrain '" + code + "' - last station null");
      return false;
    }

    if (!lastStation.getName().equals(newStation.getName())) {
      System.out.println("\tTrain '" + code + "' - cannot jump from " + lastStation.getName() + " to " + newStation.getName() + "...");
      return false;
    }

    if (!lastStage.getTrainType().equals(newStage.getTrainType())) {
      System.out.println("\tTrain '" + code + "' - cannot change type from " + lastStage.getTrainType() + " to " + newStage.getTrainType() + "...");
      return false;
    }

    if (arr.isAfter(dep)) {
      System.out.println("\tTrain '" + code + "' - cannot arrive at " + lastStation.getName() + " after departure time...");
      return false;
    }

    return super.add(component);
  }

  public Stage getFirstStage() {
    return (Stage) this.getChild(0);
  }

  public boolean setDelay(String station, int delayMinutes) {
    // Find stage with the station and every stage after it
    Stage stage = null;
    boolean found = false;
    for (RailComponent c : children) {
      Stage s = (Stage) c;
      if (s.containsStation(station)) {
        stage = s;
        found = true;
        break;
      }
    }

    if (!found)
      return false;

    // Sublist from the found stage to the end
    int startIndex = children.indexOf(stage);
    for (int i = startIndex; i < children.size(); i++) {
      Stage s = (Stage) children.get(i);
      s.setDelay(station, delayMinutes);
    }

    return true;
  }
}
