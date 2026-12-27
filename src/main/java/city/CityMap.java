package city;

import edu.princeton.cs.algs4.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

/** Owns the editable road list and rebuilds algs4 graphs after changes. */
public final class CityMap {
    public record Road(int from, int to, double km) {}
    private final List<String> names = new ArrayList<>();
    private final SeparateChainingHashST<String, Integer> ids = new SeparateChainingHashST<>();
    private final List<Road> roads = new ArrayList<>();
    private final Map<Long, Road> byEndpoints = new HashMap<>();
    private static long key(int a, int b) { return ((long) a << 32) | (b & 0xffffffffL); }
    private EdgeWeightedDigraph weighted = new EdgeWeightedDigraph(0);
    private Digraph unweighted = new Digraph(0);

    public int addLocation(String name) {
        if (name == null || name.isBlank() || name.contains("|") || name.contains("\n"))
            throw new IllegalArgumentException("Invalid location name");
        name = name.trim();
        if (ids.contains(name)) throw new IllegalArgumentException("Duplicate location: " + name);
        int id = names.size();
        names.add(name);
        ids.put(name, id);
        rebuild();
        return id;
    }

    public int id(String name) {
        Integer id = name == null ? null : ids.get(name.trim());
        if (id == null) throw new IllegalArgumentException("Unknown location: " + name);
        return id;
    }
    public String name(int id) { return names.get(id); }
    public int size() { return names.size(); }
    public List<String> names() { return List.copyOf(names); }
    public List<Road> roads() { return List.copyOf(roads); }
    public EdgeWeightedDigraph weighted() { return weighted; }
    public Digraph unweighted() { return unweighted; }

    public void addRoad(String from, String to, double km) {
        int a = id(from), b = id(to);
        if (a == b || !Double.isFinite(km) || km <= 0)
            throw new IllegalArgumentException("Road needs distinct endpoints and a finite positive distance");
        if (road(a, b) != null) throw new IllegalArgumentException("Road already exists");
        Road r = new Road(a, b, km);
        roads.add(r);
        byEndpoints.put(key(a, b), r);
        rebuild();
    }
    public Road road(int from, int to) {
        return byEndpoints.get(key(from, to));
    }
    public boolean removeRoad(String from, String to) {
        int a = id(from), b = id(to);
        boolean changed = roads.removeIf(r -> r.from == a && r.to == b);
        if (changed) byEndpoints.remove(key(a, b));
        if (changed) rebuild();
        return changed;
    }
    private void rebuild() {
        EdgeWeightedDigraph w = new EdgeWeightedDigraph(names.size());
        Digraph u = new Digraph(names.size());
        for (Road r : roads) {
            w.addEdge(new DirectedEdge(r.from, r.to, r.km));
            u.addEdge(r.from, r.to);
        }
        weighted = w;
        unweighted = u;
    }
    public static CityMap load(Path file) throws IOException {
        CityMap map = new CityMap();
        int line = 0;
        for (String raw : Files.readAllLines(file)) {
            line++;
            String s = raw.trim();
            if (s.isEmpty() || s.startsWith("#")) continue;
            String[] p = s.split("\\|", -1);
            try {
                if (p.length == 2 && p[0].equals("L")) map.addLocation(p[1]);
                else if (p.length == 4 && p[0].equals("R"))
                    map.addRoad(p[1], p[2], Double.parseDouble(p[3]));
                else throw new IllegalArgumentException("Expected L|name or R|from|to|km");
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Line " + line + ": " + e.getMessage(), e);
            }
        }
        if (map.size() == 0) throw new IllegalArgumentException("Map contains no locations");
        return map;
    }
}
