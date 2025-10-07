package state;

import models.Section;

public class SectionOperational implements SectionState {
  @Override
  public boolean setOperational(Section section) {
    System.out.println("Section is already operational.");
    return false;
  }

  @Override
  public boolean setInoperational(Section section) {
    section.setState(new SectionInoperational());
    System.out.println("Operational section is now inoperational.");
    return true;
  }

  @Override
  public boolean setClosed(Section section) {
    section.setState(new SectionClosed());
    System.out.println("Operational section is now closed.");
    return true;
  }

  @Override
  public boolean setTesting(Section section) {
    section.setState(new SectionInTesting());
    System.out.println("Operational section is now under inspection.");
    return true;
  }

  @Override
  public String getCode() {
    return "I";
  }

  @Override
  public String toString() {
    return "Operational";
  }
}
