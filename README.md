# Smart City Navigation System

An individual Data Structures term project in Java. The application models a fictional city as a directed, weighted road network. It compares a locally implemented Dijkstra search with Princeton algs4's directed breadth-first search.

## Requirements

Install a JDK 17 or newer. The official algs4 JAR is included in `lib/algs4.jar`. Run commands from this directory. The JAR license and source information are in `lib/`.

## Build and run on Windows

In PowerShell:

```powershell
.\build.ps1 -Task build
.\build.ps1 -Task run
.\build.ps1 -Task test
.\build.ps1 -Task benchmark
```

If script execution is restricted, use the direct commands below. No system policy change is needed.

```powershell
New-Item -ItemType Directory -Force build/classes | Out-Null
$sources = @(Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
javac --release 17 -encoding UTF-8 -cp lib/algs4.jar -d build/classes $sources
java -cp "build/classes;lib/algs4.jar" city.Main
java -cp "build/classes;lib/algs4.jar" city.CityTests
java -Xmx512m -cp "build/classes;lib/algs4.jar" city.Benchmark
```

On macOS or Linux, use the same javac options and replace the classpath separator with a colon, for example `java -cp "build/classes:lib/algs4.jar" city.Main`. Obtain source paths with `find src -name '*.java'`.

## Menu

1. List locations.
2. Find a minimum-distance route.
3. Compare minimum distance and minimum number of roads.
4. Add a directed road with a positive distance in kilometres.
5. Remove a directed road.
6. List outgoing roads.
7. Save the current map to a file.
8. Load a different map.
9. Verify a route against algs4 DijkstraSP.
0. Exit.

Try option 3 with **Central Station** and **General Hospital**. The default map yields 2.600 km across three roads for Dijkstra and 5.800 km across one road for BFS. Reverse roads are independent. Changes remain in memory unless saved.

## Data and tests

`data/city.txt` contains 24 fictional locations and 90 directed roads. Lines beginning with # are comments. Declare locations before roads using `L|name` and `R|from|to|km`. Names are case-sensitive. Duplicate roads, unknown endpoints and nonpositive or nonfinite distances are rejected.

The deterministic generator can create larger maps after compilation:

```powershell
java -cp "build/classes;lib/algs4.jar" city.CityGenerator 100 2026 data/generated.txt
java -cp "build/classes;lib/algs4.jar" city.Main data/generated.txt
java -cp "build/classes;lib/algs4.jar" city.NamedCityGenerator data/recreated-city.txt
```

The named generator recreates the supplied city. The test runner checks valid routes, invalid inputs, updates, directed reachability, file round trips, generated maps and all pairs in the sample map against algs4 DijkstraSP. The benchmark writes `results/benchmark.csv`. Recorded outputs are in `results/`. The technical report is in `docs/`.

## Structure

- `src/main/java/city/` contains the application, map, routes and generator.
- `src/test/java/city/` contains the test runner and benchmark.
- `docs/` contains the technical report and UML diagram.
- `lib/` contains the official dependency and its license.

## Repository and submission

Individual GitHub repository: https://github.com/osmanozcan907/OSMAN-OZCAN-SmartCity-DataStructures

Upload one ZIP to OneDrive, verify teaching staff can open the shared link, and submit that link through the course Microsoft Forms form.

## Attribution

The Princeton algs4 library supplies graph containers, the indexed priority queue, the hash table and directed BFS. The Dijkstra relaxation and path reconstruction in `Routes.java` are implemented separately. The test oracle uses algs4 DijkstraSP. This project was prepared with AI assistance. Review and understand the source and report before submission and presentation.
