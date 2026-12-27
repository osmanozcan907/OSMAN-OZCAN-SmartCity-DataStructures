package city;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

/** Deterministic synthetic directed networks, including a bidirectional ring. */
public final class CityGenerator {
    private CityGenerator() {}
    private static String name(int i) { return "Location " + i; }
    public static CityMap generate(int n, long seed) {
        if (n < 4) throw new IllegalArgumentException("At least four locations required");
        CityMap map = new CityMap();
        Random random = new Random(seed);
        for (int i = 0; i < n; i++) map.addLocation(name(i));
        for (int i = 0; i < n; i++) {
            int next = (i + 1) % n;
            add(map, i, next, 0.5 + random.nextInt(250) / 100.0);
            add(map, next, i, 0.5 + random.nextInt(250) / 100.0);
        }
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < 2; j++) {
                int to = random.nextInt(n);
                if (to != i && map.road(i, to) == null)
                    add(map, i, to, 0.4 + random.nextInt(700) / 100.0);
            }
        }
        return map;
    }
    private static void add(CityMap m, int a, int b, double km) {
        m.addRoad(name(a), name(b), km);
    }
    public static void write(CityMap map, Path path) throws IOException {
        StringBuilder out = new StringBuilder("# Synthetic directed city; distances in km\n");
        for (String name : map.names()) out.append("L|").append(name).append('\n');
        for (CityMap.Road r : map.roads())
            out.append("R|").append(map.name(r.from())).append('|').append(map.name(r.to()))
               .append('|').append(r.km()).append('\n');
        Files.writeString(path, out.toString());
    }
    public static void main(String[] args) throws IOException {
        if (args.length != 3) throw new IllegalArgumentException("Usage: CityGenerator size seed output");
        write(generate(Integer.parseInt(args[0]), Long.parseLong(args[1])), Path.of(args[2]));
    }
}
