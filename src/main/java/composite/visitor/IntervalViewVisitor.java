package composite.visitor;

import composite.RailComponent;
import models.TimeTable;
import models.Train;
import models.Stage;
import models.Station;

public class IntervalViewVisitor extends BaseViewVisitor {
  @Override
  public void visit(TimeTable timeTable) {
    for (RailComponent child : timeTable.getChildren()) {
      ((Train) child).accept(this);
    }
  }

  @Override
  public void visit(Train train) {
    Stage firstStage = train.getFirstStage();
    Stage lastStage = (Stage) train.getLastChild();
    Station firstStation = (Station) firstStage.getChild(0);
    Station lastStation = (Station) lastStage.getLastChild();
    double totalDistance = calculateTotalDistance(train);

    output.append(String.format("| %-6s | %-25s | %-25s | %-9s | %-7s | %-11s |\n",
        train.getCode(),
        firstStation.getName(),
        lastStation.getName(),
        firstStage.getDepartureTime(),
        lastStage.getArrivalTime(),
        totalDistance));
  }

  @Override
  public void visit(Stage stage) {
  }

  @Override
  public void visit(Station station) {
  }

  private double calculateTotalDistance(Train train) {
    return train.getChildren().stream()
        .mapToDouble(child -> ((Stage) child).getDistance())
        .sum();
  }
}