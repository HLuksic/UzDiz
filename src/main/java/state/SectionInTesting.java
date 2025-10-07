package state;

import models.Section;

public class SectionInTesting implements SectionState {
  @Override
  public boolean setOperational(Section section) {
    section.setState(new SectionOperational());
    System.out.println("Inspected section is now operational.");
    return true;
  }

  @Override
  public boolean setInoperational(Section section) {
    section.setState(new SectionInoperational());
    System.out.println("Inspected section is now inoperational.");
    return true;
  }

  @Override
  public boolean setClosed(Section section) {
    section.setState(new SectionClosed());
    System.out.println("Inspected section is now closed.");
    return true;
  }

  @Override
  public boolean setTesting(Section section) {
    System.out.println("Section is already under inspection.");
    return false;
  }

  @Override
  public String getCode() {
    return "T";
  }

  @Override
  public String toString() {
    return "In testing";
  }
}
