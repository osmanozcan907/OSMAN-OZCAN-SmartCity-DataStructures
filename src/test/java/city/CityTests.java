package city;

import edu.princeton.cs.algs4.DijkstraSP;
import java.nio.file.Path;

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
        System.out.println("ALL " + passed + " TESTS PASSED");
    }
}
