package client.commands;

import java.util.List;

import client.utils.StationHelper;
import models.Station;
import data.Repository;

public class ISPCommand extends BaseCommand {
  public ISPCommand(Repository repository) {
    super(repository, "ISP", "ISP code O/N");
  }

  @Override
  public void execute(String[] parts) {
    if (!parts[0].equalsIgnoreCase("ISP")) {
      handleNext(parts);
      return;
    }

    if (parts.length != 2) {
      printInvalidFormat();
      return;
    }

    String[] args = parts[1].split(" ");
    if (args.length != 2) {
      printInvalidFormat();
      return;
    }

    final String railwayCode = args[0].strip().toUpperCase();
    final String order = args[1].strip().toUpperCase();

    if (!order.equals("N") && !order.equals("O")) {
      printInvalidFormat();
      return;
    }

    try {
      String border = "+---------------------------+-------+-----------------------+\n";
      String header = "| %-25s | %-5s | %-21s |\n".formatted("Station Name", "Type",
          "Cumulative Dist. (km)");

      List<Station> stations = repository.getStationsForRailway(railwayCode, order);
      System.out.print(border + header + border);
      StationHelper.printStations(stations);
      System.out.println(border);
    } catch (Exception e) {
      System.out.println(e.getMessage());
    }
  }
}