package client.commands;

import composite.LookupMode;
import data.Repository;

public class IEVCommand extends BaseCommand {
  public IEVCommand(Repository repository) {
    super(repository, "IEV", "IEV code");
  }

  @Override
  public void execute(String[] parts) {
    if (!parts[0].equalsIgnoreCase("IEV")) {
      handleNext(parts);
      return;
    }

    if (parts.length != 2) {
      printInvalidFormat();
      return;
    }

    String code = parts[1].strip();
    String border = "+--------+------+---------------------------+---------------------------+-----------+---------+-------------+-------------+\n";
    String header = "| %-6s | %-4s | %-25s | %-25s | %-9s | %-7s | %-11s | %-11s |\n".formatted("Train", "Rail",
        "Starting Station", "Ending Station", "Departure", "Arrival", "Length (km)", "Days");

    try {
      System.out.print(border + header + border);
      repository.getTimeTable().showDetails(LookupMode.IEV, code);
      System.out.println(border);
    } catch (Exception e) {
      System.out.println(e.getMessage());
    }
  }
}