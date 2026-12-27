# Smart City Navigation System

Data Structures Individual Term Project · 2026/2027

## 1. Introduction and objectives

The application models a fictional city as a directed weighted graph. It lets a user inspect roads, find routes and change the road network. The main objective is to demonstrate how the choice of graph search affects the route returned. Dijkstra minimizes total distance, while breadth-first search (BFS) minimizes the number of road segments.

## 2. Problem definition

A location is a vertex and a road is a directed edge with a positive distance in kilometres. A two-way street is represented by two independent edges. The shortest route by distance can contain more roads than the route with the fewest segments. The application must handle unknown locations and destinations that cannot be reached.

## 3. Functional requirements

1. Load a map from a text file and list locations.
2. Accept a start and destination and return the full minimum-distance route.
3. Display total distance and number of roads.
4. Repeat queries without restarting.
5. Add or remove directed roads and use the updated graph.
6. Display outgoing roads and their weights.
7. Compare Dijkstra and BFS on the same endpoints.
8. Save and reload edited maps.
9. Verify a route against the algs4 DijkstraSP implementation.

## 4. System design and UML class diagram

The class diagram is provided in UML.svg. CityMap owns location identifiers, the road list, a lookup index and the two graph views. Routes contains the search procedures and returns immutable Route values. Main handles the console. CityGenerator creates reproducible synthetic networks and writes maps. CityTests and Benchmark exercise the same application classes.

The road list is the editable source of truth. Because algs4 graph classes do not remove edges, CityMap rebuilds both graph views after a road change. The endpoint index supports direct lookup of a road when computing a BFS route's distance.

## 5. Algorithms and data structures

The official algs4 library supplies EdgeWeightedDigraph, DirectedEdge, Digraph, SeparateChainingHashST, IndexMinPQ and BreadthFirstDirectedPaths. The directed BFS variant respects one-way roads. DijkstraSP provides a reference result in the tests and menu option 9. Java collections store names, roads and returned paths.

The independently written core algorithm is Routes.dijkstra. It initializes distances to infinity, inserts the source into an indexed priority queue, extracts the vertex with the smallest tentative distance and relaxes outgoing edges. A predecessor array reconstructs the route. Positive weights make it safe to stop when the destination is extracted. IndexMinPQ provides heap operations, while the search logic is implemented in this project.

## 6. Implementation details

Location names map to integer vertices through SeparateChainingHashST, providing expected constant-time lookup without exposing numeric IDs to users. Road endpoint pairs are indexed in a Java HashMap for distance lookup. The text format declares locations with L|name and roads with R|from|to|km. Locations must be declared before roads. Duplicate names and directed roads, missing endpoints, self-loops and nonpositive or nonfinite weights are rejected. A failed load reports its line number.

NamedCityGenerator recreates the supplied fictional city. CityGenerator creates larger seeded networks for performance evaluation. The map uses positive distances, and a two-way road requires two directed entries.

Road edits update the source list and reconstruct the graph views. This favors simple, consistent edits for a small teaching application. Rebuilding after every insertion makes bulk loading and generation slower than a batch-building design. The console supports save and load, and edits are kept in memory until saved.

## 7. Algorithm comparison and complexity

BFS visits vertices in increasing hop distance. It ignores weights during traversal, then sums the weights of the chosen roads. Dijkstra processes vertices in increasing tentative distance and relaxes weighted edges. Both return a single route when ties exist, and their tie choices can differ.

For V vertices and E directed edges, BFS takes O(V + E) time and O(V) auxiliary space. Indexed-heap Dijkstra takes O((V + E) log V) time and O(V) auxiliary space in the worst case. The stored graphs, road list and indexes together take O(V + E) space. Route reconstruction takes O(V) time in the worst case. A road edit rebuilds graphs in O(V + E) time and space. Loading one item at a time incurs repeated rebuilds and can take O(V² + VE + E²) time.

For Central Station to General Hospital, Dijkstra returns Central Station, City Hall, University, General Hospital at 2.6 km over three roads. BFS returns the direct 5.8 km road. BFS is optimal for hops and therefore does not guarantee minimum distance.

## 8. Testing methodology and results

CityTests runs 22 checks. They cover the dataset minimum, weighted and unweighted routes, all 576 ordered pairs in the sample map against algs4 DijkstraSP, identical endpoints, empty and unknown names, duplicates, negative and NaN weights, invalid vertices, road removal, updates and one-way disconnection. Additional checks cover the named generator, save and reload, malformed files, library verification and five generated maps. All 22 passed. The console demonstration exercises comparison and library verification. Evidence is in results/tests.txt and results/console-demo.txt. The figure below renders lines from the captured console output.

## 9. Performance evaluation

Benchmark generates deterministic networks using seed 2026 and selects 100 endpoint pairs per size using seed 99. Both algorithms receive the same pairs. Four warm-up rounds precede seven timed rounds, with execution order alternating. Each figure is the median microseconds per query across the seven rounds. Timings include route construction and BFS distance summation. Network generation is excluded.

| Vertices | Directed edges | Dijkstra µs/query | BFS µs/query |
| ---: | ---: | ---: | ---: |
| 24 | 90 | 3.812 | 4.260 |
| 100 | 393 | 18.834 | 6.907 |
| 300 | 1189 | 49.990 | 21.094 |
| 600 | 2395 | 81.276 | 35.414 |
| 1000 | 3992 | 137.864 | 50.052 |

The measurements were taken on Windows with OpenJDK 25.0.4.1, compiling for Java 17. The benchmark uses synthetic networks, including a bidirectional ring and random directed links. The 24-vertex benchmark is generated and differs from the named city map. Results depend on the machine, JVM, allocation and graph shape. BFS generally ran faster on larger inputs here. Its lower traversal cost does not imply that it optimizes distance. The measured values are not a proof of asymptotic complexity.

## 10. Conclusion and possible improvements

The application supports repeated route queries and editable directed roads. Tests confirm agreement between the independent Dijkstra implementation and algs4 on the sample city. The comparison demonstrates that fewer roads can mean greater distance. Possible improvements include batch graph construction, a persistent map format with stronger numeric limits, and travel-time weights.

## 11. References

- Robert Sedgewick and Kevin Wayne, Algorithms, 4th Edition, https://algs4.cs.princeton.edu/
- Princeton algs4 source and API, https://algs4.cs.princeton.edu/code/
- DijkstraSP, https://algs4.cs.princeton.edu/44sp/DijkstraSP.java.html
- BreadthFirstDirectedPaths, https://algs4.cs.princeton.edu/42digraph/BreadthFirstDirectedPaths.java.html
- Individual GitHub repository: https://github.com/osmanozcan907/OSMAN-OZCAN-SmartCity-DataStructures

## Assistance and attribution

This implementation and report were prepared with AI assistance. The algs4 dependency is distributed with its upstream license and attribution in lib/. The student should review, understand and be able to explain the implementation and results during the individual presentation.
