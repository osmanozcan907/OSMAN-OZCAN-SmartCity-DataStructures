package city;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

public final class Main {
    private static String ask(Scanner in, String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) throw new java.util.NoSuchElementException("Input closed");
        return in.nextLine().trim();
    }
    public static void main(String[] args) {
        Path path = Path.of(args.length == 0 ? "data/city.txt" : args[0]);
        try {
            CityMap map = CityMap.load(path);
            try (Scanner in = new Scanner(System.in)) {
                while (true) {
                    System.out.println("\n1 Locations  2 Dijkstra  3 Compare  4 Add road  5 Remove road");
                    System.out.println("6 Outgoing roads  7 Save  8 Load  0 Exit");
                    try {
                        String choice = ask(in, "> ");
                        switch (choice) {
                            case "0": return;
                            case "1": for (String n : map.names()) System.out.println(n); break;
                            case "2", "3": {
                                int a = map.id(ask(in, "Start: ")), b = map.id(ask(in, "Destination: "));
                                System.out.println("Dijkstra: " + Routes.format(map, Routes.dijkstra(map, a, b)));
                                if (choice.equals("3"))
                                    System.out.println("BFS:      " + Routes.format(map, Routes.bfs(map, a, b)));
                                break;
                            }
                            case "4": {
                                String a = ask(in, "From: "), b = ask(in, "To: ");
                                double km = Double.parseDouble(ask(in, "Distance (km): "));
                                map.addRoad(a, b, km);
                                System.out.println("Road added.");
                                break;
                            }
                            case "5": {
                                String a = ask(in, "From: "), b = ask(in, "To: ");
                                System.out.println(map.removeRoad(a, b) ? "Road removed." : "Road not found.");
                                break;
                            }
                            case "6": {
                                int a = map.id(ask(in, "Location: "));
                                for (CityMap.Road r : map.roads()) if (r.from() == a)
                                    System.out.println(map.name(r.to()) + " | " + r.km() + " km");
                                break;
                            }
                            case "7": CityGenerator.write(map, Path.of(ask(in, "Save path: "))); System.out.println("Saved."); break;
                            case "8": map = CityMap.load(Path.of(ask(in, "Load path: "))); System.out.println("Loaded."); break;
                            default: System.out.println("Unknown menu option.");
                        }
                    } catch (IllegalArgumentException | IOException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                }
            }
        } catch (java.util.NoSuchElementException e) {
            System.out.println("Input closed.");
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Cannot load map: " + e.getMessage());
            System.exit(1);
        }
    }
}
