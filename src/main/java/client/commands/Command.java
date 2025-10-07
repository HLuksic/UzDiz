package client.commands;

public abstract class Command {
  protected Command nextCommand;

  public void setNext(Command command) {
    this.nextCommand = command;
  }

  public abstract void execute(String[] parts);

  protected boolean handleNext(String[] parts) {
    if (nextCommand != null) {
      nextCommand.execute(parts);
      return true;
    }
    System.out.println("Invalid command.\n");
    return false;
  }
}
