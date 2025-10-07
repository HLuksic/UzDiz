package client.commands;

import java.util.List;
import client.utils.StationHelper;
import models.Station;
import data.Repository;

public class ISI2SCommand extends BaseCommand {
  public ISI2SCommand(Repository repository) {
    super(repository, "ISI2S", "ISI2S station - station");
  }

  @Override
  public void execute(String[] parts) {
    if (!parts[0].equalsIgnoreCase("ISI2S")) {
      handleNext(parts);
      return;
    }

    if (parts.length != 2) {
      printInvalidFormat();
      return;
    }

    String[] args = parts[1].split(" - ");
    if (args.length != 2) {
      printInvalidFormat();
      return;
    }

    String border = "+---------------------------+-------+-----------------------+\n";
    String header = "| %-25s | %-5s | %-21s |\n".formatted("Station Name", "Type",
        "Cumulative Dist. (km)");

    final String startStation = args[0].strip();
    final String endStation = args[1].strip();

    try {
      List<List<Station>> stations = repository.findConnectingPath(startStation, endStation);
      for (List<Station> path : stations) {
        System.out.print(border + header + border);
        StationHelper.printStations(path);
        System.out.println(border);
      }
    } catch (Exception e) {
      System.out.println(e.getMessage());
    }
  }
}