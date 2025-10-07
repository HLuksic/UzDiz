package client.commands;

import models.User;
import data.Repository;

public class DKCommand extends BaseCommand {
  public DKCommand(Repository repository) {
    super(repository, "DK", "DK name surname");
  }

  @Override
  public void execute(String[] parts) {
    if (!parts[0].equalsIgnoreCase("DK")) {
      handleNext(parts);
      return;
    }

    if (parts.length != 2) {
      printInvalidFormat();
      return;
    }

    String[] args = parts[1].split(" ");
    for (int i = 0; i < args.length; i++) {
      args[i] = args[i].strip();
    }

    if (args.length != 2) {
      printInvalidFormat();
      return;
    }

    if (!args[0].matches("^\\p{L}*$") || !args[1].matches("^\\p{L}*$")) {
      System.out.println("Invalid name or surname. Use only letters.\n");
      return;
    }

    try {
      repository.addUser(new User(args[0], args[1]));
      System.out.println("Added user.\n");
    } catch (Exception e) {
      System.out.println(e.getMessage());
    }
  }
}