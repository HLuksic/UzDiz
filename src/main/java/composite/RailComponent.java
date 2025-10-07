package composite;

import observer.TrainObserverSubject;
import observer.TrainObserver;
import composite.visitor.Element;

import java.util.ArrayList;
import java.util.List;

public abstract class RailComponent implements TrainObserverSubject, Element {
  protected String code;
  protected List<TrainObserver> observers = new ArrayList<>();
  protected RailComponent parent;

  public RailComponent(String code) {
    this.code = code;
  }

  public void setParent(RailComponent parent) {
    this.parent = parent;
  }

  public RailComponent getParent() {
    return this.parent;
  }

  public String getCode() {
    return this.code;
  }

  public boolean add(RailComponent component) {
    if (!(this instanceof RailComposite)) {
      return false;
    }
    return this.add(component);
  }

  public boolean remove(RailComponent component) {
    if (!(this instanceof RailComposite)) {
      return false;
    }
    return this.remove(component);
  }

  public RailComponent getChild(int i) {
    if (!(this instanceof RailComposite)) {
      return null;
    }
    return this.getChild(i);
  }

  public RailComponent getLastChild() {
    if (!(this instanceof RailComposite)) {
      return null;
    }
    return this.getLastChild();
  }

  public List<RailComponent> getChildren() {
    if (!(this instanceof RailComposite)) {
      return null;
    }
    return this.getChildren();
  }

  public void registerObserver(TrainObserver trainObserver, String subjectCode) {
    if (subjectCode.equals(this.code)) {
      this.observers.add(trainObserver);
      System.out.println("User subscribed to " + this.code + "\n");
    }
  }

  public void removeObserver(TrainObserver trainObserver, String subjectCode) {
    if (subjectCode.equals(this.code)) {
      this.observers.remove(trainObserver);
    }
  }

  public void notifyObservers(String message) {
    for (TrainObserver c : this.observers) {
      c.update(message);
    }
  }
}
