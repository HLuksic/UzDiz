package client.commands;

import data.Repository;
import memento.TicketMemento;
import models.Ticket;

public class IKKPVCommand extends BaseCommand {
  public IKKPVCommand(Repository repository) {
    super(repository, "IKKPV", "IKKPV [n]");
  }

  @Override
  public void execute(String[] parts) {
    if (!parts[0].equalsIgnoreCase("IKKPV")) {
      handleNext(parts);
      return;
    }

    if (parts.length > 2) {
      printInvalidFormat();
      return;
    }

    Ticket t = new Ticket();

    try {
      if (parts.length == 1) {
        for (TicketMemento m : repository.getTicketMementos()) {
          t.restoreFromMemento(m);
          System.out.println(t);
        }
        return;
      }
      int n = Integer.parseInt(parts[1].strip());
      TicketMemento m = repository.getTicketMemento(n);
      t.restoreFromMemento(m);
      System.out.println(t);
    } catch (Exception e) {
      System.out.println(e.getMessage());
    }
  }

}
