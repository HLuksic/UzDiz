package models;

import composite.RailComposite;
import composite.visitor.BaseViewVisitor;
import composite.visitor.DailyViewVisitor;
import composite.visitor.ExpandedViewVisitor;
import composite.visitor.IntervalViewVisitor;
import composite.visitor.RollingViewVisitor;
import composite.visitor.StationToStationViewVisitor;
import composite.visitor.TimeTableVisitor;
import composite.LookupMode;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Scanner;

public class TimeTable extends RailComposite {
  private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("[H:mm][HH:mm]");

  public TimeTable(String code) {
    super(code);
  }

  public void showDetails(LookupMode mode, String... args) {
    TimeTableVisitor visitor = switch (mode) {
      case IV -> new IntervalViewVisitor();
      case IEV -> new ExpandedViewVisitor(args[0]);
      case IEVD -> new DailyViewVisitor(args[0]);
      case IVRV -> new RollingViewVisitor(args[0]);
      case IVI2S -> new StationToStationViewVisitor(args[0], args[1], args[2], args[3], args[4], args[5]);
    };
    accept(visitor);
    System.out.print(((BaseViewVisitor) visitor).getOutput());
  }

  @Override
  public void accept(TimeTableVisitor visitor) {
    visitor.visit(this);
  }

  public void sort() {
    Collections.sort(children, (o1, o2) -> {
      Train train1 = (Train) o1;
      Train train2 = (Train) o2;
      LocalTime time1 = LocalTime.parse(train1.getFirstStage().getDepartureTime(), timeFormatter);
      LocalTime time2 = LocalTime.parse(train2.getFirstStage().getDepartureTime(), timeFormatter);
      return time1.compareTo(time2);
    });
  }

  public void simulateTrip(String code, String day, double timeCoefficient, Scanner scanner) {
    Train train = getTrain(code);
    if (train != null) {
      train.simulateTrip(timeCoefficient, day, scanner);
    }
  }

  public Train getTrain(String code) {
    return (Train) children.stream()
        .filter(train -> ((Train) train).getCode().equals(code))
        .findFirst()
        .orElse(null);
  }
}