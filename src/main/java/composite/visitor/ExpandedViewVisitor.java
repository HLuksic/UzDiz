package composite.visitor;

import composite.RailComponent;
import models.TimeTable;
import models.Train;
import models.Stage;
import models.Station;

public class ExpandedViewVisitor extends BaseViewVisitor {
  private final String targetTrainCode;

  public ExpandedViewVisitor(String trainCode) {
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
    Station firstStation = (Station) stage.getChild(0);
    Station lastStation = (Station) stage.getLastChild();

    output.append(String.format("| %-6s | %-4s | %-25s | %-25s | %-9s | %-7s | %-11s | %-11s |\n",
        targetTrainCode,
        stage.getCode(),
        firstStation.getName(),
        lastStation.getName(),
        stage.getDepartureTime(),
        stage.getArrivalTime(),
        stage.getDistance(),
        stage.getDays()));
  }

  @Override
  public void visit(Station station) {
  }
}