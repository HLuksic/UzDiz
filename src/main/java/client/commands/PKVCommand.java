package client.commands;

import command.CommandExecutor;
import data.Repository;
import command.SetTrainDelay;

public class PKVCommand extends BaseCommand {
  public PKVCommand(Repository repository) {
    super(repository, "PKV", "PKV code - station - minutes");
  }

  @Override
  public void execute(String[] parts) {
    if (!parts[0].equalsIgnoreCase("PKV")) {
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

    if (args.length != 3) {
      printInvalidFormat();
      return;
    }

    if (!args[2].matches("^\\d+$")) {
      System.out.println("Invalid time. Use: number(s)\n");
      return;
    }

    CommandExecutor commandExecutor = new CommandExecutor();
    commandExecutor.setCommand(new SetTrainDelay(repository, args[0], args[1], Integer.parseInt(args[2])));
    commandExecutor.executeCommand();
  }
}
