package client.commands;

import data.Repository;

public class CVPCommand extends BaseCommand {

  public CVPCommand(Repository repository) {
    super(repository, "CVP", "CVP priceN priceA priceE weekendDiscount appDiscount trainIncrease");
  }

  @Override
  public void execute(String[] parts) {
    if (!parts[0].equalsIgnoreCase("CVP")) {
      handleNext(parts);
      return;
    }

    if (parts.length != 2) {
      printInvalidFormat();
      return;
    }

    String[] args = parts[1].split(" ");
    if (args.length != 6) {
      printInvalidFormat();
      return;
    }

    try {
      double regularPrice = Double.parseDouble(args[0].replace(',', '.').strip());
      double acceleratedPrice = Double.parseDouble(args[1].replace(',', '.').strip());
      double expressPrice = Double.parseDouble(args[2].replace(',', '.').strip());
      double weekendDiscount = Double.parseDouble(args[3].replace(',', '.').strip());
      double appDiscount = Double.parseDouble(args[4].replace(',', '.').strip());
      double trainIncrease = Double.parseDouble(args[5].replace(',', '.').strip());

      repository.updatePricing(
          regularPrice,
          acceleratedPrice,
          expressPrice,
          weekendDiscount,
          appDiscount,
          trainIncrease);

      System.out.println("Pricing updated successfully.\n");
    } catch (NumberFormatException e) {
      printInvalidFormat();
    }
  }
}
