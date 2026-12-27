package city;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/** Times end-to-end route queries on already built graphs, excluding generation. */
public final class Benchmark {
    private static volatile double sink;
    private static double run(CityMap m, int[] starts, int[] ends, boolean weighted) {
        long begin = System.nanoTime();
        double sum = 0;
        for (int i = 0; i < starts.length; i++) {
            Routes.Route r = weighted ? Routes.dijkstra(m, starts[i], ends[i]) : Routes.bfs(m, starts[i], ends[i]);
            sum += r.km() + r.segments();
        }
        long elapsed = System.nanoTime() - begin;
        sink = sum;
        return elapsed / (double) starts.length / 1000.0;
    }
    public static void main(String[] args) throws Exception {
        StringBuilder csv = new StringBuilder("vertices,edges,dijkstra_us_per_query,bfs_us_per_query,queries_per_round,rounds\n");
        int count = 100, rounds = 7;
        for (int n : new int[]{24, 100, 300, 600, 1000}) {
            CityMap m = CityGenerator.generate(n, 2026);
            Random random = new Random(99);
            int[] starts = new int[count], ends = new int[count];
            for (int i = 0; i < count; i++) {
                starts[i] = random.nextInt(n);
                ends[i] = (starts[i] + 1 + random.nextInt(n - 1)) % n;
            }
            for (int i = 0; i < 4; i++) { run(m, starts, ends, true); run(m, starts, ends, false); }
            double[] d = new double[rounds], b = new double[rounds];
            for (int i = 0; i < rounds; i++) {
                if (i % 2 == 0) { d[i] = run(m, starts, ends, true); b[i] = run(m, starts, ends, false); }
                else { b[i] = run(m, starts, ends, false); d[i] = run(m, starts, ends, true); }
            }
            Arrays.sort(d); Arrays.sort(b);
            csv.append(String.format(Locale.ROOT, "%d,%d,%.3f,%.3f,%d,%d%n", n, m.roads().size(),
                d[rounds/2], b[rounds/2], count, rounds));
        }
        Files.writeString(Path.of("results/benchmark.csv"), csv);
        System.out.print(csv);
    }
}
