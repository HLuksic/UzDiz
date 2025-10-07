package client.commands;

import data.Repository;
import models.Station;
import models.Section;
import models.Railway;

import java.util.List;

public class PSP2SCommand extends BaseCommand {

  public PSP2SCommand(Repository repository) {
    super(repository, "PSP2S", "PSP2S code - station - station - state(I/Z/T/K)");
  }

  @Override
  public void execute(String[] parts) {
    if (!parts[0].equalsIgnoreCase("PSP2S")) {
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

    if (args.length != 4) {
      printInvalidFormat();
      return;
    }

    if (!args[3].matches("^(I|K|T|Z)$")) {
      System.out.println("Invalid state. Use: I/K/T/Z\n");
      return;
    }

    if (args[1].equals(args[2])) {
      System.out.println("Start and end station cannot be the same.\n");
      return;
    }

    try {
      Station start = repository.getStation(args[1], args[0]);
      Station end = repository.getStation(args[2], args[0]);
      Railway railway = repository.getRailway(args[0]);

      String direction = "N";
      if (start.getId() > end.getId())
        direction = "O";

      List<Station> stations = repository.getStationsForRailway(args[0], direction, start.getName(), end.getName());
      Section section = new Section(args[3], direction, stations);
      railway.addSection(section);
      railway.recalculateOperational();
      System.out.println();
    } catch (Exception e) {
      System.out.println(e.getMessage());
    }
  }
}
