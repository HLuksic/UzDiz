package state;

import models.Section;

public class SectionClosed implements SectionState {
  @Override
  public boolean setOperational(Section section) {
    System.out.println("Section is closed, cannot be set operational.");
    return false;
  }

  @Override
  public boolean setInoperational(Section section) {
    System.out.println("Section is closed, cannot be set inoperational.");
    return false;
  }

  @Override
  public boolean setClosed(Section section) {
    System.out.println("Section is already closed.");
    return false;
  }

  @Override
  public boolean setTesting(Section section) {
    section.setState(new SectionInTesting());
    System.out.println("Closed section is now under inspection.");
    return true;
  }

  @Override
  public String getCode() {
    return "Z";
  }

  @Override
  public String toString() {
    return "Closed";
  }
}
