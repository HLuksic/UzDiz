package models;

import java.util.List;
import java.util.ArrayList;

import state.SectionClosed;
import state.SectionInTesting;
import state.SectionInoperational;
import state.SectionOperational;
import state.SectionState;

public class Section {
  private SectionState state;
  private String direction;
  private List<String> stations;

  public Section(String state, String direction, List<Station> stations) {
    this.stations = new ArrayList<>();
    this.direction = direction;
    
    for (Station station : stations) {
      this.stations.add(station.getName());
    }

    if (state.equalsIgnoreCase("I")) {
      this.state = new SectionOperational();
    } else if (state.equalsIgnoreCase("K")) {
      this.state = new SectionInoperational();
    } else if (state.equalsIgnoreCase("Z")) {
      this.state = new SectionClosed();
    } else if (state.equalsIgnoreCase("T")) {
      this.state = new SectionInTesting();
    }
  }

  public boolean setOperational() {
    return state.setOperational(this);
  }

  public boolean setInoperational() {
    return state.setInoperational(this);
  }

  public boolean setClosed() {
    return state.setClosed(this);
  }

  public boolean setTesting() {
    return state.setTesting(this);
  }

  public String getDirection() {
    return direction;
  }

  public List<String> getStations() {
    return stations;
  }

  public void setStations(List<String> stations) {
    this.stations = stations;
  }

  public String getState() {
    return state.getCode();
  }

  public void setState(SectionState state) {
    this.state = state;
  }

  @Override
  public String toString() {
    return stations.get(0) + " - " + stations.get(stations.size() - 1) + " ~ " + state.toString();
  }
}
