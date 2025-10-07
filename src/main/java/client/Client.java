package client;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import data.DataLoader;
import data.Repository;

public class Client {
  private static Map<String, String> options = new HashMap<>();
  private static Repository repo = new Repository();
  private static DataLoader dl = DataLoader.getInstance(repo);
  private static CLI cli = CLI.getInstance(repo);
  private static final String usage = "Usage: java -jar [program].jar --zs [stations].csv " +
          "--zps [vehicles].csv --zk [compositions].csv --zvr [timetable].csv --zod [schedules].csv";

  public static void main(String[] args) {
    if (!validateArgs(args))
      return;

    for (int i = 0; i < args.length; i += 2) {
      options.put(args[i], args[i + 1]);
    }

    if (!optionsValid())
      return;

    List<String> filePaths = new ArrayList<String>();
    filePaths.add(options.get("--zs")); 
    filePaths.add(options.get("--zps")); 
    filePaths.add(options.get("--zk"));
    filePaths.add(options.get("--zvr"));
    filePaths.add(options.get("--zod"));

    if (!filesExist(filePaths))
      return;
      
    dl.loadData(filePaths);
    cli.handleInput();
  }

  private static boolean validateArgs(String[] args) {
    if (args.length != 10) {
      System.out.println("Error: Incorrect number of arguments. " + usage);
      return false;
    }
    return true;
  }

  private static boolean optionsValid() {
    if (!options.containsKey("--zs") || !options.containsKey("--zps")
        || !options.containsKey("--zk") || !options.containsKey("--zvr")
        || !options.containsKey("--zod")) {
      System.out.println("Error: Missing required options. " + usage);
      return false;
    }
    return true;
  }

  private static boolean filesExist(List<String> filePaths) {
    for (String filePath : filePaths) {
      File file = new File(filePath
          .replace("file:/", "")
          .replace("%20", " "));
      if (!file.exists()) {
        System.out.println("Error: File '" + file.getName() + "' not found.");
        return false;
      }
    }
    return true;
  }
}
