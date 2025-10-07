package strategy;

public class DiscountStrategy implements PriceCalculationStrategy {
  private final double discountPercentage;

  public DiscountStrategy(double discountPercentage) {
    this.discountPercentage = discountPercentage;
  }

  @Override
  public double calculatePrice(double basePrice) {
    return basePrice * (1 - discountPercentage / 100);
  }
}
