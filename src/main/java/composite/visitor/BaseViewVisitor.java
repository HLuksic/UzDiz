package composite.visitor;

import java.time.format.DateTimeFormatter;

public abstract class BaseViewVisitor implements TimeTableVisitor {
  protected StringBuilder output = new StringBuilder();
  protected final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("[H:mm][HH:mm]");

  public String getOutput() {
    return output.toString();
  }
}