package client.commands;

import java.time.*;
import java.time.format.DateTimeFormatter;

import composite.RailComponent;
import data.Repository;
import models.*;
import strategy.*;

public class KKPV2SCommand extends BaseCommand {
  private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("d.M.yyyy.");
  private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("[H:mm]");

  public KKPV2SCommand(Repository repository) {
    super(repository, "KKPV2S", "KKPV2S trainCode - station - station - dd.mm.yyyy. - purchaseMode(B/WM/V)");
  }

  @Override
  public void execute(String[] parts) {
    if (!validateCommand(parts))
      return;

    try {
      String[] args = parseArgs(parts[1]);
      if (!validatePurchaseMode(args[4]))
        return;

      String trainCode = args[0];
      Train train = repository.getTimeTable().getTrain(trainCode);
      if (!validateTrain(train, trainCode))
        return;

      LocalDate travelDate = LocalDate.parse(args[3], DATE_FORMATTER);
      String dayCode = translateDayOfWeek(travelDate.getDayOfWeek());

      RouteInfo routeInfo = findRouteInfo(train, args[1], args[2], travelDate, dayCode);
      if (routeInfo == null)
        return;

      createAndSaveTicket(routeInfo, args[0], args[1], args[2], args[3], args[4], travelDate.getDayOfWeek());
      System.out.println("Ticket purchased successfully!\n");

    } catch (Exception e) {
      System.out.println(e.getMessage());
    }
  }

  private boolean validateCommand(String[] parts) {
    if (!parts[0].equalsIgnoreCase("KKPV2S")) {
      handleNext(parts);
      return false;
    }
    if (parts.length != 2) {
      printInvalidFormat();
      return false;
    }
    return true;
  }

  private String[] parseArgs(String input) {
    String[] args = input.split(" - ");
    if (args.length != 5) {
      printInvalidFormat();
      return null;
    }
    for (int i = 0; i < args.length; i++) {
      args[i] = args[i].strip();
    }
    return args;
  }

  private boolean validatePurchaseMode(String mode) {
    if (!mode.equalsIgnoreCase("WM") && !mode.equalsIgnoreCase("V") && !mode.equalsIgnoreCase("B")) {
      printInvalidFormat();
      return false;
    }
    return true;
  }

  private boolean validateTrain(Train train, String code) {
    if (train == null) {
      System.out.println("Train '" + code + "' not found.\n");
      return false;
    }
    return true;
  }

  private static class RouteInfo {
    String trainType;
    double distance;
    String departureTime;
    String arrivalTime;
  }

  private RouteInfo findRouteInfo(Train train, String startStation, String endStation,
      LocalDate travelDate, String dayCode) {
    RouteInfo info = new RouteInfo();
    boolean foundStart = false;
    boolean foundEnd = false;

    for (RailComponent stageComponent : train.getChildren()) {
      Stage stage = (Stage) stageComponent;
      double firstRollingDist = 0;
      double lastRollingDist = 0;

      info.trainType = stage.getTrainType();

      for (RailComponent stationComponent : stage.getChildren()) {
        Station station = (Station) stationComponent;

        if (foundStart && !stage.getDays().contains(dayCode)) {
          System.out.println("Train '" + train.getCode() + "' does not run on " +
              travelDate.getDayOfWeek() + ".\n");
          return null;
        }

        if (station.getName().equals(startStation) &&
            !station.equals(stage.getChild(stage.getChildren().size() - 1))) {
          if (!validateDepartureTime(station.getDepartureTime(), travelDate))
            return null;
          firstRollingDist = station.getRollingDist();
          info.departureTime = station.getDepartureTime();
          foundStart = true;
          continue;
        }

        if (station.getName().equals(endStation)) {
          lastRollingDist = station.getRollingDist();
          info.arrivalTime = station.getDepartureTime();
          foundEnd = true;
          break;
        }

        lastRollingDist = station.getRollingDist();
      }

      if (foundStart) {
        info.distance = lastRollingDist - firstRollingDist;
      }

      if (foundEnd)
        break;
    }

    if (!foundStart || !foundEnd) {
      System.out.println("Train '" + train.getCode() +
          "' does not run between specified stations.\n");
      return null;
    }

    return info;
  }

  private boolean validateDepartureTime(String departureTime, LocalDate travelDate) {
    try {
      LocalTime dTime = LocalTime.parse(departureTime, TIME_FORMATTER);
      LocalDateTime departureDateTime = LocalDateTime.of(travelDate, dTime);
      if (departureDateTime.isBefore(LocalDateTime.now())) {
        System.out.println("Train has already departed.\n");
        return false;
      }
      return true;
    } catch (Exception e) {
      System.out.println("Error parsing departure time.\n");
      return false;
    }
  }

  private String translateDayOfWeek(DayOfWeek day) {
    return switch (day) {
      case MONDAY -> "Po";
      case TUESDAY -> "U";
      case WEDNESDAY -> "Sr";
      case THURSDAY -> "Č";
      case FRIDAY -> "Pe";
      case SATURDAY -> "Su";
      case SUNDAY -> "N";
    };
  }

  private void createAndSaveTicket(RouteInfo info, String trainCode, String startStation, String endStation,
      String date, String purchaseMode, DayOfWeek day) {

    double pricePerKm = switch (info.trainType) {
      case "U" -> repository.getPriceAccelKm();
      case "B" -> repository.getPriceExpressKm();
      default -> repository.getPriceRegularKm();
    };

    Ticket ticket = new Ticket(trainCode, startStation, endStation, date, purchaseMode,
        info.distance, pricePerKm, info.departureTime, info.arrivalTime);

    if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
      ticket.applyPriceStrategy(new DiscountStrategy(repository.getWeekendDiscount()));
      ticket.weekendDiscount = repository.getWeekendDiscount();
    }

    if (purchaseMode.equalsIgnoreCase("WM")) {
      ticket.applyPriceStrategy(new DiscountStrategy(repository.getWebAppDiscount()));
      ticket.webAppDiscount = repository.getWebAppDiscount();
    } else if (purchaseMode.equalsIgnoreCase("V")) {
      ticket.applyPriceStrategy(new IncreaseStrategy(repository.getTrainIncrease()));
    }

    repository.saveTicket(ticket);
  }
}