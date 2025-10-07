package client.commands;

import composite.LookupMode;
import data.Repository;

public class IEVDCommand extends BaseCommand {
  public IEVDCommand(Repository repository) {
    super(repository, "IEVD", "IEVD Po|U|Sr|Č|Pe|Su|N");
  }

  @Override
  public void execute(String[] parts) {
    if (!parts[0].equalsIgnoreCase("IEVD")) {
      handleNext(parts);
      return;
    }

    if (parts.length != 2) {
      printInvalidFormat();
      return;
    }

    String days = parts[1].strip();
    if (!days.matches("^((Po)?(U)?(Sr)?(Č)?(Pe)?(Su)?(N)?)$")) {
      printInvalidFormat();
      return;
    }

    String border = "+--------+------+---------------------------+---------------------------+-----------+" +
        "---------+-------------+-------------+\n";
    String header = "| %-6s | %-4s | %-25s | %-25s | %-9s | %-7s | %-11s | %-11s |\n".formatted("Train", "Rail",
        "Starting Station", "Ending Station", "Departure", "Arrival", "Length (km)", "Days");

    try {
      System.out.print(border + header + border);
      repository.getTimeTable().showDetails(LookupMode.IEVD, days);
      System.out.println(border);
    } catch (Exception e) {
      System.out.println(e.getMessage());
    }
  }
}