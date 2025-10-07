package client.commands;

import data.Repository;

public class IPCommand extends BaseCommand {
  public IPCommand(Repository repository) {
    super(repository, "IP", "IP");
  }

  @Override
  public void execute(String[] parts) {
    if (!parts[0].equalsIgnoreCase("IP")) {
      handleNext(parts);
      return;
    }

    if (parts.length != 1) {
      System.out.println("Command IP takes no arguments.\n");
      return;
    }

    String border = "+------+-------------------+---------------------------+---------------------------+\n";
    String header = "| %-4s | %-17s | %-25s | %-25s |\n".formatted("Code", "Total Length (km)",
        "Starting Station", "Ending Station");

    try {
      System.out.print(border + header + border);
      repository.getRailways().forEach((key, value) -> System.out.print(value));
      System.out.println(border);
    } catch (Exception e) {
      System.out.println(e.getMessage());
    }
  }
}
