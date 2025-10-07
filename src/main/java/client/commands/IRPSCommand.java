package client.commands;

import java.util.List;

import data.Repository;
import models.Railway;
import models.Section;

public class IRPSCommand extends BaseCommand {

  public IRPSCommand(Repository repository) {
    super(repository, "IRPS", "IRPS state(I|K|Z|T) [code]");
  }

  @Override
  public void execute(String[] parts) {
    if (!parts[0].equalsIgnoreCase("IRPS")) {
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

    if (args.length != 1 && args.length != 2) {
      printInvalidFormat();
      return;
    }

    if (!args[0].matches("^(I|K|T|Z)$")) {
      System.out.println("Invalid state. Use: I/K/T/Z\n");
      return;
    }

    try {
      Railway railway = null;
      List<Section> sections = null;
      
      if (args.length == 2) {
        railway = repository.getRailway(args[1]);
        sections = railway.getSections(args[0]);

        if (sections.isEmpty()) {
          System.out.println("No sections found.\n");
          return;
        }

        for (Section section : sections) {
          System.out.println(section.toString());
        }
        System.out.println();
        return;
      }

      boolean found = false;

      for (Railway r : repository.getRailways().values()) {
        sections = r.getSections(args[0]);

        if (sections.isEmpty())
          continue;

        found = true;
        System.out.println(r.getCode());

        for (Section section : r.getSections(args[0]))
          System.out.println("  " + section.toString());

        System.out.println();
      }

      if (!found)
        System.out.println("No sections found.\n");
    } catch (Exception e) {
      System.out.println(e.getMessage());
    }
  }
}
