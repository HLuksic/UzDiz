package composite.visitor;

import composite.RailComponent;
import models.TimeTable;
import models.Train;
import models.Stage;
import models.Station;

public class DailyViewVisitor extends BaseViewVisitor {
  private final String targetDay;

  public DailyViewVisitor(String day) {
    this.targetDay = day;
  }

  @Override
  public void visit(TimeTable timeTable) {
    for (RailComponent trainComponent : timeTable.getChildren()) {
      ((Train) trainComponent).accept(this);
    }
  }

  @Override
  public void visit(Train train) {
    for (RailComponent stageComponent : train.getChildren()) {
      Stage stage = (Stage) stageComponent;
      if (stage.getDays().contains(targetDay)) {
        stage.accept(this);
      }
    }
  }

  @Override
  public void visit(Stage stage) {
    Station firstStation = (Station) stage.getChild(0);
    Station lastStation = (Station) stage.getLastChild();

    output.append(String.format("| %-6s | %-4s | %-25s | %-25s | %-9s | %-7s | %-11s | %-11s |\n",
        ((Train) stage.getParent()).getCode(),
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