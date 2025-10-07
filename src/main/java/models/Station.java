package models;

import composite.RailComponent;
import composite.visitor.TimeTableVisitor;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class Station extends RailComponent implements Cloneable {
  private static int count = 0;
  private int id;
  private String name;
  private String railwayCode;
  private String type;
  private String status;
  private String railwayCategory;
  private String railwayType;
  private String railwayStatus;
  private int platforms;
  private int tracks;
  private boolean passengerHandling;
  private boolean freightHandling;
  private double loadLimitAxle;
  private double loadLimitMeter;
  private double distFromPrevStation;
  private int timeFromPrevStationRegular;
  private int timeFromPrevStationAccel;
  private int timeFromPrevStationExpress;
  private String departureTime;
  private double rollingDist;
  private static double cumulativeDist;

  public Station(String name, String railwayCode, String type, String status, boolean passengerHandling,
      boolean freightHandling, String railwayCategory, int platforms, String railwayType, int tracks,
      double loadLimitAxle, double loadLimitMeter, String railwayStatus, double distFromPrevStation,
      int timeFromPrevStationRegular, int timeFromPrevStationAccel, int timeFromPrevStationExpress) {
    super(name);
    this.id = count++;
    this.name = name;
    this.railwayCode = railwayCode;
    this.type = type;
    this.status = status;
    this.railwayCategory = railwayCategory;
    this.railwayType = railwayType;
    this.railwayStatus = railwayStatus;
    this.platforms = platforms;
    this.tracks = tracks;
    this.passengerHandling = passengerHandling;
    this.freightHandling = freightHandling;
    this.loadLimitAxle = loadLimitAxle;
    this.loadLimitMeter = loadLimitMeter;
    this.distFromPrevStation = distFromPrevStation;
    this.timeFromPrevStationRegular = timeFromPrevStationRegular;
    this.timeFromPrevStationAccel = timeFromPrevStationAccel;
    this.timeFromPrevStationExpress = timeFromPrevStationExpress;
  }

  @Override
  public void accept(TimeTableVisitor visitor) {
    visitor.visit(this);
  }

  @Override
  public Station clone() {
    try {
      Station cloned = (Station) super.clone();
      // Create a new ArrayList for observers instead of sharing the reference
      cloned.observers = new ArrayList<>();
      return cloned;
    } catch (CloneNotSupportedException e) {
      throw new RuntimeException("Failed to clone Station", e);
    }
  }

  @Override
  public String toString() {
    return String.format("| %-25s | %-5s | %-21s |\n", name, type, cumulativeDist);
  }

  public void setDepartureTime(String time) {
    departureTime = time;
  }

  public void setCumulativeDist(double d) {
    cumulativeDist = d;
  }

  public void setRollingDist(double d) {
    rollingDist = d;
  }

  public int getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getRailwayCode() {
    return railwayCode;
  }

  public double getDistFromPrevStation() {
    return distFromPrevStation;
  }

  public double getCumulativeDist() {
    return cumulativeDist;
  }

  public String getDepartureTime() {
    return departureTime;
  }

  public int getTimeFromPrevStationRegular() {
    return timeFromPrevStationRegular;
  }

  public int getTimeFromPrevStationAccel() {
    return timeFromPrevStationAccel;
  }

  public int getTimeFromPrevStationExpress() {
    return timeFromPrevStationExpress;
  }

  public double getRollingDist() {
    return rollingDist;
  }

  public String getTrainType() {
    String type = "N";
    if (timeFromPrevStationAccel != -1)
      type += "U";
    if (timeFromPrevStationExpress != -1)
      type += "B";
    return type;
  }

  public void setDelay(int delayMinutes) {
    LocalTime d = LocalTime.parse(departureTime, DateTimeFormatter.ofPattern("[H:mm]"));
    d = d.plusMinutes(delayMinutes);
    departureTime = d.format(DateTimeFormatter.ofPattern("[H:mm]"));
  }
}
