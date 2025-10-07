package client;

import java.util.Scanner;
import client.commands.*;
import data.Repository;

public class CLI {
  private static CLI instance;
  private Repository repository;
  private final Scanner scanner;
  private final Command commandChain;
  private final String help = "Enter a command:\n  - " +
      Colors.ANSI_BLUE + "IP" + Colors.ANSI_RESET + ": List railways, \n  - " +
      Colors.ANSI_BLUE + "ISP code order(O/N)" + Colors.ANSI_RESET + ": List stations of railway,\n  - " +
      Colors.ANSI_BLUE + "ISI2S station - station" + Colors.ANSI_RESET + ": Find route between stations,\n  - " +
      Colors.ANSI_BLUE + "IK code" + Colors.ANSI_RESET + ": List vehicle composition details, \n  - " +
      Colors.ANSI_BLUE + "IV" + Colors.ANSI_RESET + ": List all schedule summaries," + "\n  - " +
      Colors.ANSI_BLUE + "IEV code" + Colors.ANSI_RESET + ": List schedule summary for train," + "\n  - " +
      Colors.ANSI_BLUE + "IEVD day(Po|U|Sr|Č|Pe|Su|N)" +
      Colors.ANSI_RESET + ": List schedule summaries for days," + "\n  - " +
      Colors.ANSI_BLUE + "IVRV code" + Colors.ANSI_RESET + ": List full schedule for train," + "\n  - " +
      Colors.ANSI_BLUE + "IVI2S station - station - day(Po/U/Sr/Č/Pe/Su/N) - H:mm - H:mm - S|P|K|V" +
      Colors.ANSI_RESET + ": Find specific schedule(s),\n  - " +
      Colors.ANSI_BLUE + "DK name surname" + Colors.ANSI_RESET + ": Add user," + "\n  - " +
      Colors.ANSI_BLUE + "DPK name surname - code [- station]" + Colors.ANSI_RESET + ": Add user and subscribe,"
      + "\n  - " +
      Colors.ANSI_BLUE + "PK" + Colors.ANSI_RESET + ": List users, \n  - " +
      Colors.ANSI_BLUE + "SVV code - day - coefficient" + Colors.ANSI_RESET + ": Simulate train trip, \n  - " +
      Colors.ANSI_BLUE + "CVP priceN priceA priceE weekendDiscount appDiscount trainIncrease" + Colors.ANSI_RESET
      + ": Set pricing factors, \n  - " +
      Colors.ANSI_BLUE + "KKPV2S trainCode - station - station - date - purchaseMode(B/WM/V)" + Colors.ANSI_RESET
      + ": Buy ticket, \n  - " +
      Colors.ANSI_BLUE + "IKKPV [index]" + Colors.ANSI_RESET + ": Print ticket(s), \n  - " +
      Colors.ANSI_BLUE + "UKP2S station - station - dd.mm.yyyy. - hh:mm - hh:mm - purchaseType(WM/B/V)" + 
      Colors.ANSI_RESET + ": Compare tickets, \n  - " +
      Colors.ANSI_BLUE + "PSP2S code - station - station - state(I/Z/T/K)" + 
      Colors.ANSI_RESET + ": Set railway section state, \n  - " +
      Colors.ANSI_BLUE + "IRPS state(I|K|Z|T) [code]" + Colors.ANSI_RESET + ": Find sections by state, \n  - " +
      Colors.ANSI_BLUE + "PKV code - station - minutes" + Colors.ANSI_RESET + ": Delay train, \n  - " +
      Colors.ANSI_BLUE + "Q" + Colors.ANSI_RESET + ": Quit\n";
      

  private CLI(Repository repo) {
    this.repository = repo;
    this.scanner = new Scanner(System.in);

    Command ipCommand = new IPCommand(repository);
    Command ispCommand = new ISPCommand(repository);
    Command isi2sCommand = new ISI2SCommand(repository);
    Command ikCommand = new IKCommand(repository);
    Command ivCommand = new IVCommand(repository);
    Command ievCommand = new IEVCommand(repository);
    Command ievdCommand = new IEVDCommand(repository);
    Command ivrvCommand = new IVRVCommand(repository);
    Command ivi2sCommand = new IVI2SCommand(repository);
    Command dkCommand = new DKCommand(repository);
    Command dpkCommand = new DPKCommand(repository);
    Command pkCommand = new PKCommand(repository);
    Command svvCommand = new SVVCommand(repository);
    Command cvpCommand = new CVPCommand(repository);
    Command kkpv2sCommand = new KKPV2SCommand(repository);
    Command ikkpvCommand = new IKKPVCommand(repository);
    Command ukp2sCommand = new UKP2SCommand(repository);
    Command psp2sCommand = new PSP2SCommand(repository);
    Command irpsCommand = new IRPSCommand(repository);
    Command pkvCommand = new PKVCommand(repository);

    ((InteractiveCommand) svvCommand).setScanner(scanner);

    ipCommand.setNext(ispCommand);
    ispCommand.setNext(isi2sCommand);
    isi2sCommand.setNext(ikCommand);
    ikCommand.setNext(ivCommand);
    ivCommand.setNext(ievCommand);
    ievCommand.setNext(ievdCommand);
    ievdCommand.setNext(ivrvCommand);
    ivrvCommand.setNext(ivi2sCommand);
    ivi2sCommand.setNext(dkCommand);
    dkCommand.setNext(dpkCommand);
    dpkCommand.setNext(pkCommand);
    pkCommand.setNext(svvCommand);
    svvCommand.setNext(cvpCommand);
    cvpCommand.setNext(kkpv2sCommand);
    kkpv2sCommand.setNext(ikkpvCommand);
    ikkpvCommand.setNext(ukp2sCommand);
    ukp2sCommand.setNext(psp2sCommand);
    psp2sCommand.setNext(irpsCommand);
    irpsCommand.setNext(pkvCommand);

    this.commandChain = ipCommand;
  }

  public static CLI getInstance(Repository repo) {
    if (instance == null) {
      instance = new CLI(repo);
    }
    return instance;
  }

  public void handleInput() {
    try (scanner) {
      System.out.println(help);

      while (true) {
        System.out.print(Colors.ANSI_BLUE + "> " + Colors.ANSI_RESET);
        String input = scanner.nextLine().trim();

        if (input.isEmpty())
          continue;

        String[] parts = input.split(" ", 2);

        if (parts[0].strip().equalsIgnoreCase("Q")) {
          System.out.println("Quitting...\n");
          return;
        }

        commandChain.execute(parts);
      }
    }
  }
}