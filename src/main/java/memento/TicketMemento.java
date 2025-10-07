package memento;

import java.time.LocalDate;

public class TicketMemento {
  private final String trainCode;
  private final String startStation;
  private final String endStation;
  private final LocalDate travelDate;
  private final String purchaseType;
  private final double distance;
  private final double basePrice;
  private final double finalPrice;
  private final double webAppDiscount;
  private final double weekendDiscount;
  private final String departureTime;
  private final String arrivalTime;

  public TicketMemento(String trainCode, String startStation, String endStation,
      LocalDate travelDate, String purchaseType, double distance, double basePrice, double finalPrice,
      double webAppDiscount, double weekendDiscount, String departureTime, String arrivalTime) {
    this.trainCode = trainCode;
    this.startStation = startStation;
    this.endStation = endStation;
    this.travelDate = travelDate;
    this.purchaseType = purchaseType;
    this.distance = distance;
    this.basePrice = basePrice;
    this.finalPrice = finalPrice;
    this.webAppDiscount = webAppDiscount;
    this.weekendDiscount = weekendDiscount;
    this.arrivalTime = arrivalTime;
    this.departureTime = departureTime;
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

  public double getWebAppDiscount() {
    return webAppDiscount;
  }

  public double getWeekendDiscount() {
    return weekendDiscount;
  }

  public String getDepartureTime() {
    return departureTime;
  }

  public String getArrivalTime() {
    return arrivalTime;
  }
}
