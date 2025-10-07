package models;

import memento.TicketMemento;
import strategy.PriceCalculationStrategy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Ticket {
  private String trainCode;
  private String startStation;
  private String endStation;
  private String departureTime;
  private String arrivalTime;
  private LocalDate travelDate;
  private LocalDateTime purchaseDate = LocalDateTime.now();
  private String purchaseType;
  private double distance;
  public double basePrice;
  private double finalPrice;
  public double weekendDiscount = 0.00;
  public double webAppDiscount = 0.00;

  public Ticket() {
  }

  public Ticket(String trainCode, String startStation, String endStation,
      String date, String purchaseType, double distance, double pricePerKm,
      String departureTime, String arrivalTime) {
    this.trainCode = trainCode;
    this.startStation = startStation;
    this.endStation = endStation;
    this.travelDate = LocalDate.parse(date, DateTimeFormatter.ofPattern("d.M.yyyy."));
    this.purchaseType = purchaseType;
    this.distance = distance;
    this.basePrice = distance * pricePerKm;
    this.finalPrice = this.basePrice;
    this.departureTime = departureTime;
    this.arrivalTime = arrivalTime;
  }

  public TicketMemento createMemento() {
    return new TicketMemento(trainCode, startStation, endStation, travelDate, purchaseType, distance,
        basePrice, finalPrice, webAppDiscount, weekendDiscount, departureTime, arrivalTime);
  }

  public void restoreFromMemento(TicketMemento memento) {
    this.trainCode = memento.getTrainCode();
    this.startStation = memento.getStartStation();
    this.endStation = memento.getEndStation();
    this.travelDate = memento.getTravelDate();
    this.purchaseType = memento.getPurchaseType();
    this.distance = memento.getDistance();
    this.basePrice = memento.getBasePrice();
    this.finalPrice = memento.getFinalPrice();
    this.webAppDiscount = memento.getWebAppDiscount();
    this.weekendDiscount = memento.getWeekendDiscount();
    this.departureTime = memento.getDepartureTime();
    this.arrivalTime = memento.getArrivalTime();
  }

  public void applyPriceStrategy(PriceCalculationStrategy strategy) {
    // TODO: množivo ili se zbraja?
    this.finalPrice = strategy.calculatePrice(finalPrice);
  }

  public String getTrainCode() {
    return trainCode;
  }

  public String getStartStation() {
    return startStation;
  }

  public String getEndStation() {
    return endStation;
  }

  public LocalDate getTravelDate() {
    return travelDate;
  }

  public String getPurchaseType() {
    return purchaseType;
  }

  public double getDistance() {
    return distance;
  }

  public double getBasePrice() {
    return basePrice;
  }

  public double getFinalPrice() {
    return finalPrice;
  }

  @Override
  public String toString() {
    String separator = "|\n";
    String border = "-----------------------------------------\n";
    String date = String.format("| %-39s\n", travelDate.format(DateTimeFormatter.ofPattern("d.M.yyyy.")));
    String trainLine = String.format("| Train: %-32s\n", trainCode);
    String fromLine = String.format("| From:     %s - %s\n", startStation, departureTime);
    String toLine = String.format("| To:       %s - %s\n", endStation, arrivalTime);
    String distanceLine = String.format("| Distance: %.2f km\n", distance);
    String priceLine = String.format("| Base Price:  %.2f €\n", basePrice);
    if (weekendDiscount > 0.00) {
      priceLine += String.format("|             -%.2f %% (weekend)\n", weekendDiscount);
    }
    if (webAppDiscount > 0.00) {
      priceLine += String.format("|             -%.2f %% (web/app)\n", webAppDiscount);
    }
    priceLine += String.format("|            = %.2f €\n", finalPrice);
    String purchaseLine = String.format("| Purchase Type: %-24s\n", purchaseType);
    String purchaseTime = String.format("| Purchase Time: %-24s\n",
        purchaseDate.format(DateTimeFormatter.ofPattern("D.M.yyyy. HH:mm")));

    return border +
        date +
        separator +
        trainLine +
        separator +
        fromLine +
        toLine +
        distanceLine +
        separator +
        priceLine +
        separator +
        purchaseLine +
        purchaseTime +
        border;
  }
}
