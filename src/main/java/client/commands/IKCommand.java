package client.commands;

import models.Composition;
import data.Repository;

public class IKCommand extends BaseCommand {
  public IKCommand(Repository repository) {
    super(repository, "IK", "IK code");
  }

  @Override
  public void execute(String[] parts) {
    if (!parts[0].equalsIgnoreCase("IK")) {
      handleNext(parts);
      return;
    }

    if (parts.length != 2) {
      printInvalidFormat();
      return;
    }

    String border = "+--------------+------------+--------------------------------------------------------------" +
        "---------++------+---------+------------------+-------+\n";
    String header = "| %-12s | %-10s | %-70s | %-4s | %-7s | %-14s | %-5s |\n".formatted("Vehicle Role", "Code",
        "Description", "Year", "Purpose", "Top Speed (km/h)", "Power");
    final String code = parts[1].strip();

    try {
      Composition composition = repository.getComposition(code);
      System.out.print(border + header + border);
      System.out.print(composition);
      System.out.println(border);
    } catch (Exception e) {
      System.out.println(e.getMessage());
    }
  }
}