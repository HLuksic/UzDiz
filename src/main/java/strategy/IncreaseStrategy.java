package strategy;

public class IncreaseStrategy implements PriceCalculationStrategy {
  private final double increasePercentage;

  public IncreaseStrategy(double increasePercentage) {
    this.increasePercentage = increasePercentage;
  }

  @Override
  public double calculatePrice(double basePrice) {
    return basePrice * (1 + increasePercentage / 100);
  }
}
