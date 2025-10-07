package observer;

public interface TrainObserverSubject {
    public void registerObserver(TrainObserver observer, String subjectCode);
    public void removeObserver(TrainObserver observer, String subjectCode);
    public void notifyObservers(String msg);
}
