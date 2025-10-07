package command;

import data.Repository;

public class SetTrainDelay implements Command {
  private final String trainId;
  private final String station;
  private final int delayMinutes;
  private final Repository receiver;

  public SetTrainDelay(Repository receiver, String trainId, String station, int delayMinutes) {
      this.receiver = receiver;
      this.station = station;
      this.trainId = trainId;
      this.delayMinutes = delayMinutes;
  }

  @Override
  public void execute() {
      receiver.setDelay(trainId, station, delayMinutes);
  }
}
