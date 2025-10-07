package client.commands;

import composite.LookupMode;
import data.Repository;

public class IVCommand extends BaseCommand {
  public IVCommand(Repository repository) {
    super(repository, "IV", "IV");
  }

  @Override
  public void execute(String[] parts) {
    if (!parts[0].equalsIgnoreCase("IV")) {
      handleNext(parts);
      return;
    }

    if (parts.length != 1) {
      System.out.println("Command IV takes no arguments.\n");
      return;
    }

    String border = "+--------+---------------------------+---------------------------+-----------+---------+-------------+\n";
    String header = "| %-6s | %-25s | %-25s | %-9s | %-7s | %-11s |\n".formatted("Train",
        "Starting Station", "Ending Station", "Departure", "Arrival", "Length (km)");

    try {
      System.out.print(border + header + border);
      repository.getTimeTable().showDetails(LookupMode.IV);
      System.out.println(border);
    } catch (Exception e) {
      System.out.println(e.getMessage());
    }
  }
}