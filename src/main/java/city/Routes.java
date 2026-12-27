package city;

import edu.princeton.cs.algs4.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Routes {
    private Routes() {}
    public record Route(List<Integer> vertices, double km) {
        public Route { vertices = List.copyOf(vertices); }
        public int segments() { return Math.max(0, vertices.size() - 1); }
        public boolean reachable() { return !vertices.isEmpty(); }
    }
    private static void validate(CityMap map, int s, int t) {
        if (s < 0 || t < 0 || s >= map.size() || t >= map.size())
            throw new IllegalArgumentException("Vertex out of range");
    }
    /** Dijkstra relaxation and predecessor reconstruction implemented here.
     * IndexMinPQ supplies only the indexed binary heap.
     */
    public static Route dijkstra(CityMap map, int s, int t) {
        validate(map, s, t);
        int n = map.size();
        double[] dist = new double[n];
        int[] prev = new int[n];
        boolean[] settled = new boolean[n];
        java.util.Arrays.fill(dist, Double.POSITIVE_INFINITY);
        java.util.Arrays.fill(prev, -1);
        IndexMinPQ<Double> frontier = new IndexMinPQ<>(n);
        dist[s] = 0;
        frontier.insert(s, 0.0);
        while (!frontier.isEmpty()) {
            int v = frontier.delMin();
            settled[v] = true;
            if (v == t) break;
            for (DirectedEdge e : map.weighted().adj(v)) {
                int w = e.to();
                if (settled[w]) continue;
                double candidate = dist[v] + e.weight();
                if (candidate < dist[w]) {
                    dist[w] = candidate;
                    prev[w] = v;
                    if (frontier.contains(w)) frontier.decreaseKey(w, candidate);
                    else frontier.insert(w, candidate);
                }
            }
        }
        if (!settled[t]) return new Route(List.of(), Double.POSITIVE_INFINITY);
        List<Integer> path = new ArrayList<>();
        for (int v = t; v != -1; v = prev[v]) path.add(v);
        Collections.reverse(path);
        return new Route(path, dist[t]);
    }
    /** Directed BFS minimizes the number of roads, ignoring their weights. */
    public static Route bfs(CityMap map, int s, int t) {
        validate(map, s, t);
        BreadthFirstDirectedPaths search = new BreadthFirstDirectedPaths(map.unweighted(), s);
        if (!search.hasPathTo(t)) return new Route(List.of(), Double.POSITIVE_INFINITY);
        List<Integer> path = new ArrayList<>();
        for (int v : search.pathTo(t)) path.add(v);
        double km = 0;
        for (int i = 1; i < path.size(); i++)
            km += map.road(path.get(i-1), path.get(i)).km();
        return new Route(path, km);
    }
    public static String format(CityMap map, Route route) {
        if (!route.reachable()) return "Unreachable";
        List<String> names = new ArrayList<>();
        for (int v : route.vertices()) names.add(map.name(v));
        return String.join(" -> ", names) + String.format(java.util.Locale.ROOT,
            " | %.3f km | %d road(s)", route.km(), route.segments());
    }
}
