package client.commands;

import java.util.Scanner;
import data.Repository;

public class SVVCommand extends BaseCommand implements InteractiveCommand {
  private Scanner scanner;

  public SVVCommand(Repository repository) {
    super(repository, "SVV", "SVV code - day - coefficient");
  }

  @Override
  public void setScanner(Scanner scanner) {
    this.scanner = scanner;
  }

  @Override
  public void execute(String[] parts) {
    if (!parts[0].equalsIgnoreCase("SVV")) {
      handleNext(parts);
      return;
    }

    if (parts.length != 2) {
      printInvalidFormat();
      return;
    }

    String[] args = parts[1].split("-");
    if (args.length != 3) {
      printInvalidFormat();
      return;
    }

    String code = args[0].strip();
    String day = args[1].strip();

    try {
      double coefficient = Double.parseDouble(args[2].strip());
      repository.getTimeTable().simulateTrip(code, day, coefficient, scanner);
    } catch (NumberFormatException e) {
      System.out.println("Invalid coefficient format. Must be a number.\n");
    } catch (Exception e) {
      System.out.println(e.getMessage());
    }
  }
}