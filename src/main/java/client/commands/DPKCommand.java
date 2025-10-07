package client.commands;

import models.Train;
import data.Repository;

public class DPKCommand extends BaseCommand {
  public DPKCommand(Repository repository) {
    super(repository, "DPK", "DPK name surname - code - station");
  }

  @Override
  public void execute(String[] parts) {
    if (!parts[0].equalsIgnoreCase("DPK")) {
      handleNext(parts);
      return;
    }

    if (parts.length != 2) {
      printInvalidFormat();
      return;
    }

    String[] args = parts[1].split("-");
    for (int i = 0; i < args.length; i++) {
      args[i] = args[i].strip();
    }

    if (args.length != 2 && args.length != 3) {
      printInvalidFormat();
      return;
    }

    if (!args[0].matches("^[\\p{L}\\s]*$")) {
      System.out.println("Invalid name or surname. Use only letters.\n");
      return;
    }

    try {
      Train t = repository.getTrain(args[1].strip());
      if (args.length == 2) {
        t.registerObserver(repository.getUser(args[0].strip()), args[1].strip());
      } else {
        t.registerObserver(repository.getUser(args[0].strip()), args[2].strip());
      }
      System.out.println("User subscribed.\n");
    } catch (Exception e) {
      System.out.println(e.getMessage());
    }
  }
}