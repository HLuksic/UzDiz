package client.commands;

import data.Repository;

public abstract class BaseCommand extends Command {
  protected Repository repository;
  protected String commandName;
  protected String format;

  public BaseCommand(Repository repository, String commandName, String format) {
    this.repository = repository;
    this.commandName = commandName;
    this.format = format;
  }

  protected void printInvalidFormat() {
    System.out.println("Invalid " + commandName + " format. Use: " + format + "\n");
  }
}
