package client.commands;

import data.Repository;

public class PKCommand extends BaseCommand {
  public PKCommand(Repository repository) {
    super(repository, "PK", "PK");
  }

  @Override
  public void execute(String[] parts) {
    if (!parts[0].equalsIgnoreCase("PK")) {
      handleNext(parts);
      return;
    }

    if (parts.length != 1) {
      System.out.println("Command PK takes no arguments.\n");
      return;
    }

    String border = "+-----+---------------------------+---------------------------+\n";
    String header = "| %-3s | %-25s | %-25s |\n".formatted("ID", "Name", "Surname");

    try {
      System.out.print(border + header + border);
      repository.getUsers().forEach((user) -> System.out.print(user));
      System.out.println(border);
    } catch (Exception e) {
      System.out.println(e.getMessage());
    }
  }
}