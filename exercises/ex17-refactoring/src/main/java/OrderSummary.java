import java.util.Locale;

/**
 * Exercise (Chapter 13: Refactoring Techniques) — cleaning up a long method.
 *
 * <p>This exercise works differently from most of the others: <strong>the code
 * below is already correct and {@code OrderSummaryTest} already passes.</strong>
 * Your job is not to make a red test go green — it is to improve the
 * <em>structure</em> of {@link #summarize(String, String[], double[])} without
 * changing what it does. When you are finished, every test in
 * {@code OrderSummaryTest} must <strong>still pass</strong>. That is the whole
 * point of refactoring: behaviour is preserved, design improves.
 *
 * <p>Refactorings to apply (see the {@code // TODO} markers in the body):
 *
 * <ul>
 *   <li><em>Extract Method</em> (13.2) — the report-building block at the end is
 *       a separate job and belongs in its own method; so is the per-item line
 *       formatting.
 *   <li><em>Split Loop</em> (13.5) — one loop currently does two unrelated jobs
 *       (totalling prices and counting premium items). Split it into two loops,
 *       each doing one thing, then consider extracting each into its own method.
 *   <li><em>Slide Statements</em> (13.6) — several accumulator variables are
 *       declared far above the code that uses them. Slide each declaration down
 *       next to its first use so related code sits together.
 *   <li><em>Replace magic numbers with named constants</em> — {@code 0.13},
 *       {@code 200.0}, {@code 0.10} and {@code 100.0} appear as bare literals.
 *       Give each one a {@code private static final} constant with a name that
 *       explains it.
 * </ul>
 *
 * <p>You do not have to do this by hand: IntelliJ's automated Extract Method
 * (Ctrl+Alt+M on Windows/Linux, ⌥⌘M on macOS) will do most of the work — select
 * the statements, invoke it, and name the new method. "Introduce Constant"
 * (Ctrl+Alt+C / ⌥⌘C) handles the magic numbers.
 *
 * <p>Work in small steps and <strong>re-run the tests after every step</strong>.
 * If a step turns the tests red, undo it and try a smaller one. Edit only this
 * file — {@code OrderSummaryTest} is off limits.
 *
 * <p>Relevant reading: 13.2 Extract Method, 13.5 Split Loop, 13.6 Slide
 * Statements.
 */
public class OrderSummary {

  /**
   * Builds a human-readable, multi-line summary of an order.
   *
   * <p>An order gets a 10% discount when its subtotal is more than $200, and tax
   * is then charged on the discounted amount. An item costing $100 or more counts
   * as a "premium" item.
   *
   * @param customer the customer's name
   * @param itemNames the name of each item, in order
   * @param itemPrices the price of each item, in the same order as {@code itemNames}
   * @return the formatted summary, with lines separated by {@code \n}
   */

  public static String summarize(String customer, String[] itemNames, double[] itemPrices) {

    double subtotal = loopAdder(itemPrices);
    double premiumLevel = 100.0;
    int premiumCount = loopCounter(itemPrices, premiumLevel);

    double discountRate = 0.10;
    double discountThreshold = 200.0;
    double discount = getDiscount(discountThreshold, subtotal, discountRate);

    double taxRate = 0.13;
    double taxable = adder(subtotal, multiplier(discount, -1));
    double tax = getTax(taxable, taxRate);
    double total = adder(taxable, tax);

    return orderSummary(itemNames, itemPrices, customer, premiumCount, subtotal, discount, tax, total);
  }

  public static String orderSummary(String[] itemNames, double[] itemPrices, String customer, int premiumCount, double subtotal, double discount, double tax, double total){
    StringBuilder report = new StringBuilder();
    report.append("Order summary for ").append(customer).append("\n");
    report.append("----------------------\n");

    for (int i = startIndex(); compareIndex(getLength(itemPrices), i);) {
      report.append(itemFormat(itemNames[i], itemPrices[i]));
      i = adder(i, 1);
    }

    report.append(String.format(Locale.US, "Items: %d\n", getLength(itemPrices)));
    report.append(String.format(Locale.US, "Premium items: %d\n", premiumCount));
    report.append(String.format(Locale.US, "Subtotal: $%.2f\n", subtotal));
    report.append(String.format(Locale.US, "Discount: $%.2f\n", discount));
    report.append(String.format(Locale.US, "Tax: $%.2f\n", tax));
    report.append(String.format(Locale.US, "Total: $%.2f", total));
    return report.toString();
  }

  public static String itemFormat(String itemName, double itemPrice) {
    return (String.format(Locale.US, "%s: $%.2f\n", itemName, itemPrice));
  }

  public static boolean compareIndex(int length, int i) {
    return i < length;
  }

  public static boolean isPremium(double price, double premiumLevel) {
    return price >= premiumLevel;
  }

  public static double adder(double lastNum, double addend) {
    return lastNum + addend;
  }

  public static int adder(int lastNum, int addend) {
    return lastNum + addend;
  }

  public static double multiplier(double value1, double value2) {
    return value1 * value2;
  }

  public static boolean aboveThreshold(double value, double price) {
    return isPremium(value, price) && (value != price);
  }

  public static double startAccumulate() {
    return 0.0;
  }

  public static int startIndex() {
    return 0;
  }

  public static int getLength(double[] lengthList) {
    return lengthList.length;
  }

  public static double loopAdder(double[] itemPrices) {
    double subtotal = startAccumulate();
    for (int i = startIndex(); compareIndex(getLength(itemPrices), i);) {
      subtotal = adder(itemPrices[i], subtotal);
      i = adder(i, 1);
    }
    return subtotal;
  }

  public static int loopCounter(double[] itemPrices, double threshold) {
    int premiumCount = startIndex();
    for (int i = startIndex(); compareIndex(itemPrices.length, i);) {
      if (isPremium(itemPrices[i], threshold)) {
        premiumCount = adder(premiumCount, 1);
      }
      i = adder(i, 1);
    }
    return premiumCount;
  }

  public static double getDiscount(double discountThreshold, double subtotal, double discountRate) {
    double discount = startAccumulate();
    if (aboveThreshold(subtotal, discountThreshold)) {
      discount = multiplier(discountRate, subtotal);
    }
    return discount;
  }

  public static double getTax(double taxable, double taxRate) {
    return taxable * taxRate;
  }



}
