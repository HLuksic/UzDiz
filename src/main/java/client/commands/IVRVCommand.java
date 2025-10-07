package client.commands;

import composite.LookupMode;
import data.Repository;

public class IVRVCommand extends BaseCommand {
  public IVRVCommand(Repository repository) {
    super(repository, "IVRV", "IVRV code");
  }

  @Override
  public void execute(String[] parts) {
    if (!parts[0].equalsIgnoreCase("IVRV")) {
      handleNext(parts);
      return;
    }

    if (parts.length != 2) {
      printInvalidFormat();
      return;
    }

    String code = parts[1].strip();
    String border = "+--------+-------+---------------------------+-----------+-----------------------+\n";
    String header = "| %-6s | %-5s | %-25s | %-9s | %-21s |\n".formatted("Train", "Rail",
        "Station", "Departure", "Cumulative Dist. (km)");

    try {
      System.out.print(border + header + border);
      repository.getTimeTable().showDetails(LookupMode.IVRV, code);
      System.out.println(border);
    } catch (Exception e) {
      System.out.println(e.getMessage());
    }
  }
}