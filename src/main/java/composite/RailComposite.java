package composite;

import java.util.ArrayList;
import java.util.List;

import observer.TrainObserver;

public abstract class RailComposite extends RailComponent {
  protected List<RailComponent> children = new ArrayList<>();

  public RailComposite(String code) {
    super(code);
  }

  @Override
  public boolean add(RailComponent component) {
    component.setParent(this);
    return children.add(component);
  }

  @Override
  public boolean remove(RailComponent component) {
    if (children.remove(component)) {
      component.setParent(null);
      return true;
    }
    return false;
  }

  @Override
  public RailComponent getChild(int i) {
    return children.get(i);
  }

  @Override
  public RailComponent getLastChild() {
    return children.isEmpty() ? null : children.get(children.size() - 1);
  }

  @Override
  public List<RailComponent> getChildren() {
    return children;
  }

  @Override
  public void registerObserver(TrainObserver trainObserver, String subjectCode) {
    System.out.println("Registering observer for " + subjectCode + " on " + this.code);
    if (subjectCode.equals(this.code)) {
      this.observers.add(trainObserver);
      return;
    } else {
      for (RailComponent child : children) {
        child.registerObserver(trainObserver, subjectCode);
      }
    }
  }

  @Override
  public void removeObserver(TrainObserver trainObserver, String subjectCode) {
    if (subjectCode.equals(this.code)) {
      this.observers.add(trainObserver);
    } else if (subjectCode.equals(this.code)) {
      this.observers.remove(trainObserver);
    }
  }
}
