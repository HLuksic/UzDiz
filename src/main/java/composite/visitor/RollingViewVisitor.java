package composite.visitor;

import composite.RailComponent;
import models.TimeTable;
import models.Train;
import models.Stage;
import models.Station;

public class RollingViewVisitor extends BaseViewVisitor {
  private final String targetTrainCode;
  private double cumulativeDistance = 0.0;

  public RollingViewVisitor(String trainCode) {
    this.targetTrainCode = trainCode;
  }

  @Override
  public void visit(TimeTable timeTable) {
    Train train = timeTable.getTrain(targetTrainCode);
    if (train != null) {
      train.accept(this);
    }
  }

  @Override
  public void visit(Train train) {
    for (RailComponent stageComponent : train.getChildren()) {
      ((Stage) stageComponent).accept(this);
    }
  }

  @Override
  public void visit(Stage stage) {
    boolean isFirstStation = true;

    for (RailComponent stationComponent : stage.getChildren()) {
      Station station = (Station) stationComponent;
      String stageCode = isFirstStation ? stage.getCode() : "  ⌇";

      if (!isFirstStation) {
        cumulativeDistance += station.getDistFromPrevStation();
      }

      output.append(String.format("| %-6s | %-5s | %-25s | %-9s | %-21.1f |\n",
          targetTrainCode,
          stageCode,
          station.getName(),
          station.getDepartureTime(),
          station.getRollingDist()));

      isFirstStation = false;
    }
  }

  @Override
  public void visit(Station station) {
  }
}
