package state;

import models.Section;

public class SectionInoperational implements SectionState {
  @Override
  public boolean setOperational(Section section) {
    section.setState(new SectionOperational());
    System.out.println("Inoperational section is now operational.");
    return true;
  }

  @Override
  public boolean setInoperational(Section section) {
    System.out.println("Section is already inoperational.");
    return false;
  }

  @Override
  public boolean setClosed(Section section) {
    section.setState(new SectionClosed());
    System.out.println("Inoperational section is now closed.");
    return true;
  }

  @Override
  public boolean setTesting(Section section) {
    section.setState(new SectionInTesting());
    System.out.println("Inoperational section is now under inspection.");
    return true;
  }

  @Override
  public String getCode() {
    return "K";
  }

  @Override
  public String toString() {
    return "Inoperational";
  }
}
