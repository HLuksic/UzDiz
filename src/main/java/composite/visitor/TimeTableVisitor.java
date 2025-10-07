package composite.visitor;

import models.TimeTable;
import models.Train;
import models.Stage;
import models.Station;

public interface TimeTableVisitor {
  void visit(TimeTable timeTable);

  void visit(Train train);

  void visit(Stage stage);

  void visit(Station station);
}
