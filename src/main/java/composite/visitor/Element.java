package composite.visitor;

public interface Element {
  void accept(TimeTableVisitor visitor);
}
