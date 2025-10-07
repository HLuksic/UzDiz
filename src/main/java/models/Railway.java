package models;

import state.SectionState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Railway {
  private String code;
  private double totalLength;
  private List<Station> stations;
  private List<Section> sections;

  public Railway(String code) {
    this.code = code;
    this.stations = new ArrayList<>();
    this.sections = new ArrayList<>();
  }

  public void addStation(Station station) {
    stations.add(station);
  }

  public Station getStartStation() {
    return stations.isEmpty() ? null : stations.get(0);
  }

  public Station getEndStation() {
    return stations.isEmpty() ? null : stations.get(stations.size() - 1);
  }
  
  public List<Station> getStations() {
    return stations;
  }

  public List<Station> getStations(boolean reverse) {
    List<Station> reverseStations = new ArrayList<Station>(stations);
    Collections.reverse(reverseStations);
    return reverseStations;
  }

  public List<Station> getStations(String start, String end, boolean reverse) {
    int startIndex = start.isBlank() ? 0 : stations.indexOf(getStation(start));
    int endIndex = end.isBlank() ? stations.size() - 1 : stations.indexOf(getStation(end));

    List<Station> stationSubList = stations.subList(startIndex, endIndex + 1);
    List<Station> clonedStations = new ArrayList<>();

    for (Station station : stationSubList) {
        clonedStations.add(station.clone());
    }

    if (reverse) {
      Collections.reverse(clonedStations);
    }
    
    return clonedStations;
  }

  private Station getStation(String name) {
    for (Station station : stations) {
      if (station.getName().equals(name)) {
        return station;
      }
    }
    return null;
  }

  public double getTotalLength() {
    return totalLength;
  }

  public String getCode() {
    return code;
  }
  
  public void setLength(double length) {
    this.totalLength = length;
  }

  public boolean addSection(Section section) {
    // Try to find section with same stations and direction
    for (Section s : sections) {
      if (s.getStations().containsAll(section.getStations()) && s.getDirection().equals(section.getDirection())) {
        if (section.getState().equals("Z"))
          return s.setClosed();
        if (section.getState().equals("I"))
          return s.setOperational();
        if (section.getState().equals("K"))
          return s.setInoperational();
        if (section.getState().equals("T"))
          return s.setTesting();
      }
    }

    // Try to find intersection with existing sections
    for (Section s : sections) {
      if (!Collections.disjoint(s.getStations(), section.getStations())) {
        System.out.println("Can't update intersecting sections.");
        return false;
      }
    }

    System.out.println("Section added successfully.");
    return sections.add(section);
  }

  public void recalculateOperational() {
    List<Station> all = getStations();
    List<Section> newOps = new ArrayList<>();
    List<Station> buffer = new ArrayList<>();
    List<Section> broken = getSections("K");
    broken.addAll(getSections("T"));
    broken.addAll(getSections("Z"));

    for (Station st : all) {
      boolean blocked = false;
      for (Section sec : broken) {
        if (sec.getStations().contains(st.getName())) {
          blocked = true;
          break;
        }
      }
      if (blocked) {
        if (!buffer.isEmpty()) {
          newOps.add(new Section("I", "N", new ArrayList<>(buffer)));
          buffer.clear();
        }
      } else {
        buffer.add(st);
      }
    }
    if (!buffer.isEmpty()) {
      newOps.add(new Section("I", "N", buffer));
    }
    sections.removeIf(s -> s.getState().equals("I"));
    sections.addAll(newOps);
  }

  public List<Section> getSections(String state) {
    List<Section> filteredSections = new ArrayList<>();
    for (Section section : sections) {
      if (section.getState().equals(state)) {
        filteredSections.add(section);
      }
    }
    return filteredSections;
  }

  @Override
  public String toString() {
    return String.format(
        "| %-4s | %-17s | %-25s | %-25s |\n",
        code, totalLength, getStartStation().getName(), getEndStation().getName()
    );
  }
}