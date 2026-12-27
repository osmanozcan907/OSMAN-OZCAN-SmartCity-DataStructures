package city;

import edu.princeton.cs.algs4.DijkstraSP;
import java.nio.file.Path;
import java.nio.file.Files;

public final class CityTests {
    private static int passed;
    private static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
        passed++;
        System.out.println("PASS " + label);
    }
    private static void rejects(Runnable action, String label) {
        try { action.run(); } catch (IllegalArgumentException e) { check(true, label); return; }
        throw new AssertionError("Expected rejection: " + label);
    }
    public static void main(String[] args) throws Exception {
        CityMap m = CityMap.load(Path.of("data/city.txt"));
        check(m.size() >= 20 && m.roads().size() >= 35, "Dataset minimum");
        int a = m.id("Central Station"), b = m.id("General Hospital");
        Routes.Route d = Routes.dijkstra(m, a, b), f = Routes.bfs(m, a, b);
        check(Math.abs(d.km() - 2.6) < 1e-9 && d.segments() == 3, "Weighted shortest route");
        check(f.segments() == 1 && Math.abs(f.km() - 5.8) < 1e-9, "BFS fewest roads can be longer");
        boolean match = true;
        for (int s = 0; s < m.size(); s++) {
            DijkstraSP oracle = new DijkstraSP(m.weighted(), s);
            for (int t = 0; t < m.size(); t++)
                if (Math.abs(Routes.dijkstra(m, s, t).km() - oracle.distTo(t)) > 1e-9) match = false;
        }
        check(match, "All city pairs match algs4 DijkstraSP");
        check(Routes.dijkstra(m, a, a).segments() == 0 && Routes.bfs(m, a, a).km() == 0, "Same start and destination");
        rejects(() -> m.id(""), "Empty location rejected");
        rejects(() -> m.id("Unknown"), "Unknown location rejected");
        rejects(() -> m.addLocation("City Hall"), "Duplicate location rejected");
        rejects(() -> m.addRoad("Central Station", "City Hall", 3), "Duplicate road rejected");
        rejects(() -> m.addRoad("Central Station", "City Hall", -2), "Negative weight rejected");
        rejects(() -> m.addRoad("Central Station", "City Hall", Double.NaN), "NaN rejected");
        rejects(() -> Routes.dijkstra(m, -1, b), "Invalid vertex rejected");
        check(m.removeRoad("Central Station", "General Hospital"), "Road removed");
        check(Routes.bfs(m, a, b).segments() > 1, "Graph rebuilt after removal");
        m.addRoad("Central Station", "General Hospital", 0.1);
        check(Math.abs(Routes.dijkstra(m, a, b).km() - 0.1) < 1e-9, "New road changes shortest path");
        CityMap isolated = new CityMap();
        isolated.addLocation("A"); isolated.addLocation("B");
        isolated.addRoad("A", "B", 1);
        check(!Routes.dijkstra(isolated, 1, 0).reachable() && !Routes.bfs(isolated, 1, 0).reachable(),
            "Unreachable reverse direction");
        check(!isolated.removeRoad("B", "A"), "Missing road removal");
        CityMap named = NamedCityGenerator.generate();
        CityMap original = CityMap.load(Path.of("data/city.txt"));
        check(named.names().equals(original.names()) && named.roads().equals(original.roads()),
            "Named generator reproduces sample map");
        Path temp = Files.createTempFile("smart-city-test-", ".txt");
        try {
            CityGenerator.write(original, temp);
            CityMap restored = CityMap.load(temp);
            check(restored.names().equals(original.names()) && restored.roads().equals(original.roads()),
                "Save and reload preserves map");
            Files.writeString(temp, "L|A\nR|A|Missing|1\n");
            try {
                CityMap.load(temp);
                throw new AssertionError("Malformed map accepted");
            } catch (IllegalArgumentException e) {
                check(e.getMessage().contains("Line 2"), "Invalid file reports line number");
            }
        } finally {
            Files.deleteIfExists(temp);
        }
        check(Routes.libraryDijkstra(original, a, b).km() == Routes.dijkstra(original, a, b).km(),
            "Library verification route");
        boolean randomMatch = true;
        for (int seed = 0; seed < 5; seed++) {
            CityMap generated = CityGenerator.generate(20 + seed, seed);
            for (int s = 0; s < generated.size(); s++) {
                DijkstraSP oracle = new DijkstraSP(generated.weighted(), s);
                for (int t = 0; t < generated.size(); t++) {
                    Routes.Route route = Routes.dijkstra(generated, s, t);
                    Routes.Route hops = Routes.bfs(generated, s, t);
                    if (!route.reachable() || !hops.reachable()
                        || Math.abs(route.km() - oracle.distTo(t)) > 1e-9
                        || route.km() > hops.km() + 1e-9) randomMatch = false;
                }
            }
        }
        check(randomMatch, "Generated maps agree with oracle and BFS distance bound");
        System.out.println("ALL " + passed + " TESTS PASSED");
    }
}
