package models;

import java.util.Locale;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.time.LocalTime;

import composite.RailComponent;
import composite.RailComposite;
import composite.visitor.TimeTableVisitor;

public class Stage extends RailComposite {
  Locale loc = new Locale.Builder().setLanguage("hr").setRegion("HR").build();
  DateFormat dateFormat = DateFormat.getDateInstance(DateFormat.DEFAULT, loc);
  protected String departureTime;
  protected String duration;
  protected String arrivalTime;
  protected String days;
  protected String trainType;
  protected double distance;
  protected Date rollingTime;
  DateTimeFormatter formatter = DateTimeFormatter.ofPattern("[H:mm]");

  public Stage(String railCode, String trainType, String departureTime, String duration, String days) {
    super(railCode);
    this.trainType = trainType;
    this.departureTime = departureTime;
    this.duration = duration;
    this.days = days;
    try {
      SimpleDateFormat sdf = new SimpleDateFormat("H:mm");
      Date date = sdf.parse(this.departureTime);
      rollingTime = date;
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  @Override
  public void accept(TimeTableVisitor visitor) {
    visitor.visit(this);
  }

  @Override
  public boolean add(RailComponent component) {
    if (component instanceof Station) {
      Station station = (Station) component;

      if (!this.children.isEmpty()) {
        if (trainType.equals("U") && station.getTrainType().contains("U")) {
          rollingTime.setTime(rollingTime.getTime() + station.getTimeFromPrevStationAccel() * 60000);
        } else if (trainType.equals("B") && station.getTrainType().contains("B")) {
          rollingTime.setTime(rollingTime.getTime() + station.getTimeFromPrevStationExpress() * 60000);
        } else if (trainType.equals("N")) {
          rollingTime.setTime(rollingTime.getTime() + station.getTimeFromPrevStationRegular() * 60000);
        }
        this.distance += station.getDistFromPrevStation();
      }

      station.setRollingDist(distance);
      station.setDepartureTime(new SimpleDateFormat("H:mm").format(rollingTime));
      this.arrivalTime = station.getDepartureTime();

      if (trainType.equals("N"))
        return super.add(component);
      else if (trainType.equals("U") && station.getTrainType().contains("U"))
        return super.add(component);
      else if (trainType.equals("B") && station.getTrainType().contains("B"))
        return super.add(component);
    }
    return false;
  }

  public boolean containsStation(String name) {
    for (RailComponent station : children) {
      if (((Station) station).getName().equals(name))
        return true;
    }
    return false;
  }

  public String getDays() {
    return this.days;
  }

  public String getDepartureTime() {
    return this.departureTime;
  }

  public String getDuration() {
    return this.duration;
  }

  public String getArrivalTime() {
    return this.arrivalTime;
  }

  public double getDistance() {
    return this.distance;
  }

  public String getTrainType() {
    return this.trainType;
  }

  public void setDelay(String station, int delayMinutes) {
    LocalTime d = LocalTime.parse(departureTime, formatter);
    LocalTime a = LocalTime.parse(arrivalTime, formatter);
    Station first = (Station) children.get(0);

    a = a.plusMinutes(delayMinutes);
    arrivalTime = a.format(formatter);
    
    Station foundStation = null;
    for (RailComponent c : children) {
      Station st = (Station) c;
      if (st.getName().equals(station)) {
        foundStation = st;
        break;
      }
    }
    
    // If we find the station, sublist
    if (foundStation != null) {
      int startIndex = children.indexOf(foundStation);
      for (int i = startIndex; i < children.size(); i++) {
        Station s = (Station) children.get(i);
        s.setDelay(delayMinutes);
      }

      // Only change departure time if the station is the first one
      if (first.getName().equals(station)) {
        d = d.plusMinutes(delayMinutes);
        departureTime = d.format(formatter);
      }

      return;
    }

    // If we don't find the station, add delay to all stations and change departure time
    d = d.plusMinutes(delayMinutes);
    departureTime = d.format(formatter);
    
    for (RailComponent c : children) {
      Station s = (Station) c;
      s.setDelay(delayMinutes);
    }
  }
}
