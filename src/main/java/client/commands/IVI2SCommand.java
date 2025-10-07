package client.commands;

import composite.LookupMode;
import data.Repository;

public class IVI2SCommand extends BaseCommand {
  public IVI2SCommand(Repository repository) {
    super(repository, "IVI2S", "IVI2S station - station - Po/U/Sr/Č/Pe/Su/N - hh:mm - hh:mm - S|P|K|V+");
  }

  @Override
  public void execute(String[] parts) {
    if (!parts[0].equalsIgnoreCase("IVI2S")) {
      handleNext(parts);
      return;
    }

    if (parts.length != 2) {
      printInvalidFormat();
      return;
    }

    String[] args = parts[1].split(" - ");
    for (int i = 0; i < args.length; i++) {
      args[i] = args[i].strip();
    }

    if (args.length != 6) {
      printInvalidFormat();
      return;
    }

    if (!args[3].matches("^^(?:[01]?\\d|2[0-9]):[0-5]\\d$") ||
        !args[4].matches("^^(?:[01]?\\d|2[0-9]):[0-5]\\d$")) {
      System.out.println("Invalid time. Use: [H:mm]\n");
      return;
    } else if (!args[5].matches("^[SPKV]*$")) {
      System.out.println("Invalid table options. Use: [S/P/K/V]\n");
      return;
    }

    try {
      repository.getTimeTable().showDetails(LookupMode.IVI2S, args[0], args[1], args[2], args[3], args[4], args[5]);
    } catch (Exception e) {
      e.printStackTrace();
    }
  }
} // ivi2s Varaždin - Zagreb glavni kolodvor - Po - 3:12 - 6:00 - S