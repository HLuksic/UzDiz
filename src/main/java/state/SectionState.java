package state;

import models.Section;

public interface SectionState {
  boolean setOperational(Section section);
  boolean setInoperational(Section section);
  boolean setClosed(Section section);
  boolean setTesting(Section section);
  String getCode();
}
