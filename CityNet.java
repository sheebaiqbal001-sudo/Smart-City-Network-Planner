package citynet;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Scanner;

public class CityNet {

    static Scanner input = new Scanner(System.in);
    static class Location {
        String name;
        char type; // H = Hospital, N = Normal

        Location(String name, char type) {
            this.name = name;
            this.type = type;
        }
    }
    static class Road {
        int from;
        int to;
        double distance;

        Road(int from, int to, double distance) {
            this.from = from;
            this.to = to;
            this.distance = distance;
        }
    }

    static ArrayList<Location> locations = new ArrayList<Location>();
    static ArrayList<Road> roads = new ArrayList<Road>();
    static class HashNode {
        String name;
        int index;
        HashNode next;

        HashNode(String name, int index) {
            this.name = name;
            this.index = index;
        }
    }

    static class HashTable {
        HashNode[] table = new HashNode[31];
        int size = 0;
        int collisions = 0;
        int hash(String name) {
            int value = 0;

            for (int i = 0; i < name.length(); i++) {
                value = (value * 31 + Character.toLowerCase(name.charAt(i)))
                        % table.length;
            }

            return value;
        }
        void insert(String name, int index) {
            int position = hash(name);

            if (table[position] != null) {
                collisions++;
            }

            HashNode newNode = new HashNode(name, index);
            newNode.next = table[position];
            table[position] = newNode;
            size++;
        }
        int search(String name) {
            int position = hash(name);
            HashNode current = table[position];

            while (current != null) {
                if (current.name.equalsIgnoreCase(name)) {
                    return current.index;
                }
                current = current.next;
            }

            return -1;
        }

        void display() {
            System.out.println("\nHASH TABLE");

            for (int i = 0; i < table.length; i++) {
                System.out.print("Bucket " + i + ": ");

                HashNode current = table[i];

                if (current == null) {
                    System.out.print("Empty");
                }

                while (current != null) {
                    System.out.print(current.name + " -> " + current.index + "  ");
                    current = current.next;
                }

                System.out.println();
            }

            System.out.println("Number of entries: " + size);
            System.out.println("Number of collisions: " + collisions);
            System.out.println("Load factor: " + (double) size / table.length);
        }
    }

    static HashTable directory = new HashTable();
    static void rebuildHashTable() {
        directory = new HashTable();

        for (int i = 0; i < locations.size(); i++) {
            directory.insert(locations.get(i).name, i);
        }
    }

    static int findLocation(String name) {
        return directory.search(name);
    }

    static void loadCity(String fileName) throws Exception {
        Scanner file = new Scanner(new File(fileName));

        int numberOfLocations = file.nextInt();
        int numberOfRoads = file.nextInt();

        for (int i = 0; i < numberOfLocations; i++) {
            String name = file.next();
            char type = file.next().charAt(0);

            locations.add(new Location(name, type));
        }
        rebuildHashTable();

        for (int i = 0; i < numberOfRoads; i++) {
            String fromName = file.next();
            String toName = file.next();
            double distance = file.nextDouble();

            int from = findLocation(fromName);
            int to = findLocation(toName);

            roads.add(new Road(from, to, distance));
        }

        file.close();
    }

    static String locationName(int index) {
        return locations.get(index).name;
    }

    static int askLocation(String message) {
        System.out.print(message);
        String name = input.nextLine();

        int index = findLocation(name);

        if (index == -1) {
            System.out.println("Location not found.");
        }

        return index;
    }

    static boolean roadExists(int a, int b) {
        for (int i = 0; i < roads.size(); i++) {
            Road r = roads.get(i);

            if ((r.from == a && r.to == b) || (r.from == b && r.to == a)) {
                return true;
            }
        }

        return false;
    }
    static void locationDirectory() {
        System.out.println("\n1. Search location");
        System.out.println("2. Add location");
        System.out.println("3. Delete location");
        System.out.println("4. Display hash table");
        System.out.print("Choose: ");

        String choice = input.nextLine();

        if (choice.equals("1")) {
            int index = askLocation("Enter location name: ");

            if (index != -1) {
                Location place = locations.get(index);

                System.out.println("Name: " + place.name);

                if (place.type == 'H') {
                    System.out.println("Type: Hospital");
                } else {
                    System.out.println("Type: Normal");
                }

                System.out.println("Connected roads:");

                boolean found = false;

                for (int i = 0; i < roads.size(); i++) {
                    Road r = roads.get(i);

                    if (r.from == index) {
                        System.out.println(locationName(r.to) + " - " + r.distance + " km");
                        found = true;
                    } else if (r.to == index) {
                        System.out.println(locationName(r.from) + " - " + r.distance + " km");
                        found = true;
                    }
                }

                if (!found) {
                    System.out.println("No roads connected.");
                }
            }
        } else if (choice.equals("2")) {
            System.out.print("Enter new location name: ");
            String name = input.nextLine();

            if (findLocation(name) != -1 || name.trim().length() == 0) {
                System.out.println("Name is empty or already exists.");
                return;
            }

            System.out.print("Enter type (H or N): ");
            char type = input.nextLine().toUpperCase().charAt(0);

            if (type != 'H' && type != 'N') {
                System.out.println("Type must be H or N.");
                return;
            }

            locations.add(new Location(name, type));
            rebuildHashTable();

            System.out.println("Location added.");
        } else if (choice.equals("3")) {
            int index = askLocation("Enter location to delete: ");

            if (index != -1) {
                for (int i = roads.size() - 1; i >= 0; i--) {
                    Road r = roads.get(i);

                    if (r.from == index || r.to == index) {
                        roads.remove(i);
                    }
                }

                locations.remove(index);
                for (int i = 0; i < roads.size(); i++) {
                    Road r = roads.get(i);

                    if (r.from > index) r.from--;
                    if (r.to > index) r.to--;
                }

                rebuildHashTable();
                System.out.println("Location deleted.");
            }
        } else if (choice.equals("4")) {
            directory.display();
        } else {
            System.out.println("Invalid choice.");
        }
    }
    static ArrayList<Integer>[] makeAdjacencyList() {
        ArrayList<Integer>[] graph = new ArrayList[locations.size()];

        for (int i = 0; i < graph.length; i++) {
            graph[i] = new ArrayList<Integer>();
        }

        for (int i = 0; i < roads.size(); i++) {
            Road r = roads.get(i);
            graph[r.from].add(r.to);
            graph[r.to].add(r.from);
        }

        return graph;
    }
    static double[][] makeAdjacencyMatrix() {
        int n = locations.size();
        double[][] matrix = new double[n][n];

        for (int i = 0; i < roads.size(); i++) {
            Road r = roads.get(i);
            matrix[r.from][r.to] = r.distance;
            matrix[r.to][r.from] = r.distance;
        }

        return matrix;
    }
    static void cityMap() {
        System.out.println("\n1. Display adjacency list");
        System.out.println("2. Display adjacency matrix");
        System.out.println("3. Add road");
        System.out.println("4. Remove road");
        System.out.println("5. Show city information");
        System.out.print("Choose: ");

        String choice = input.nextLine();

        if (choice.equals("1")) {
            ArrayList<Integer>[] graph = makeAdjacencyList();

            for (int i = 0; i < graph.length; i++) {
                System.out.print(locationName(i) + " -> ");

                for (int j = 0; j < graph[i].size(); j++) {
                    System.out.print(locationName(graph[i].get(j)) + " ");
                }

                System.out.println();
            }
        } else if (choice.equals("2")) {
            double[][] matrix = makeAdjacencyMatrix();

            System.out.print("             ");
            for (int i = 0; i < locations.size(); i++) {
                System.out.print(locationName(i) + " ");
            }
            System.out.println();

            for (int i = 0; i < locations.size(); i++) {
                System.out.print(locationName(i) + " ");

                for (int j = 0; j < locations.size(); j++) {
                    if (i == j) {
                        System.out.print("0 ");
                    } else if (matrix[i][j] == 0) {
                        System.out.print("- ");
                    } else {
                        System.out.print(matrix[i][j] + " ");
                    }
                }

                System.out.println();
            }
        } else if (choice.equals("3")) {
            int a = askLocation("Road starts at: ");
            int b = askLocation("Road ends at: ");

            if (a == -1 || b == -1) return;

            if (a == b || roadExists(a, b)) {
                System.out.println("Invalid road or road already exists.");
                return;
            }

            System.out.print("Enter distance in km: ");
            double distance = input.nextDouble();
            input.nextLine();

            if (distance <= 0) {
                System.out.println("Distance must be positive.");
                return;
            }

            roads.add(new Road(a, b, distance));
            System.out.println("Road added.");
        } else if (choice.equals("4")) {
            int a = askLocation("First location: ");
            int b = askLocation("Second location: ");

            if (a == -1 || b == -1) return;

            boolean removed = false;

            for (int i = 0; i < roads.size(); i++) {
                Road r = roads.get(i);

                if ((r.from == a && r.to == b) || (r.from == b && r.to == a)) {
                    roads.remove(i);
                    removed = true;
                    break;
                }
            }

            if (removed) System.out.println("Road removed.");
            else System.out.println("Road does not exist.");
        } else if (choice.equals("5")) {
            ArrayList<Integer>[] graph = makeAdjacencyList();

            int busiest = 0;

            for (int i = 1; i < graph.length; i++) {
                if (graph[i].size() > graph[busiest].size()) {
                    busiest = i;
                }
            }

            System.out.println("Number of locations: " + locations.size());
            System.out.println("Number of roads: " + roads.size());
            System.out.println("Busiest junction: " + locationName(busiest)
                    + " (" + graph[busiest].size() + " roads)");
        } else {
            System.out.println("Invalid choice.");
        }
    }
    static void bfs(int start) {
        ArrayList<Integer>[] graph = makeAdjacencyList();
        boolean[] visited = new boolean[locations.size()];
        Queue<Integer> queue = new LinkedList<Integer>();

        queue.add(start);
        visited[start] = true;

        System.out.print("BFS order: ");

        while (!queue.isEmpty()) {
            int current = queue.remove();
            System.out.print(locationName(current) + " ");

            for (int i = 0; i < graph[current].size(); i++) {
                int neighbour = graph[current].get(i);

                if (!visited[neighbour]) {
                    visited[neighbour] = true;
                    queue.add(neighbour);
                }
            }
        }

        System.out.println();
    }

    static void dfs(int current, boolean[] visited, ArrayList<Integer>[] graph) {
        visited[current] = true;
        System.out.print(locationName(current) + " ");

        for (int i = 0; i < graph[current].size(); i++) {
            int neighbour = graph[current].get(i);

            if (!visited[neighbour]) {
                dfs(neighbour, visited, graph);
            }
        }
    }

    static void networkCheck() {
        System.out.println("\n1. BFS and DFS");
        System.out.println("2. Check city connectivity");
        System.out.println("3. Fewest roads between two locations");
        System.out.print("Choose: ");

        String choice = input.nextLine();

        if (choice.equals("1")) {
            int start = askLocation("Starting location: ");

            if (start != -1) {
                bfs(start);

                System.out.print("DFS order: ");
                dfs(start, new boolean[locations.size()], makeAdjacencyList());
                System.out.println();
            }
        } else if (choice.equals("2")) {
            boolean[] visited = new boolean[locations.size()];
            ArrayList<Integer>[] graph = makeAdjacencyList();
            int areas = 0;

            for (int i = 0; i < locations.size(); i++) {
                if (!visited[i]) {
                    areas++;
                    System.out.print("Area " + areas + ": ");
                    dfs(i, visited, graph);
                    System.out.println();
                }
            }

            if (areas == 1) {
                System.out.println("The city is connected.");
            } else {
                System.out.println("The city is not connected. Total areas: " + areas);
            }
        } else if (choice.equals("3")) {
            int start = askLocation("Start location: ");
            int end = askLocation("End location: ");

            if (start == -1 || end == -1) return;

            ArrayList<Integer>[] graph = makeAdjacencyList();
            boolean[] visited = new boolean[locations.size()];
            int[] parent = new int[locations.size()];
            Arrays.fill(parent, -1);

            Queue<Integer> queue = new LinkedList<Integer>();
            queue.add(start);
            visited[start] = true;

            while (!queue.isEmpty()) {
                int current = queue.remove();

                for (int i = 0; i < graph[current].size(); i++) {
                    int neighbour = graph[current].get(i);

                    if (!visited[neighbour]) {
                        visited[neighbour] = true;
                        parent[neighbour] = current;
                        queue.add(neighbour);
                    }
                }
            }

            if (!visited[end]) {
                System.out.println("No route exists.");
            } else {
                ArrayList<Integer> path = new ArrayList<Integer>();
                int current = end;

                while (current != -1) {
                    path.add(current);
                    current = parent[current];
                }

                Collections.reverse(path);

                System.out.print("Route: ");
                for (int i = 0; i < path.size(); i++) {
                    System.out.print(locationName(path.get(i)) + " ");
                }

                System.out.println("\nNumber of roads: " + (path.size() - 1));
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }
    static class UnionFind {
        int[] parent;

        UnionFind(int n) {
            parent = new int[n];

            for (int i = 0; i < n; i++) {
                parent[i] = i;
            }
        }

        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }

            return parent[x];
        }

        boolean union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);

            if (rootA == rootB) return false;

            parent[rootA] = rootB;
            return true;
        }
    }
    static class MinHeap {
        ArrayList<Road> heap = new ArrayList<Road>();

        void add(Road road) {
            heap.add(road);
            int child = heap.size() - 1;

            while (child > 0) {
                int parent = (child - 1) / 2;

                if (heap.get(parent).distance <= heap.get(child).distance) {
                    break;
                }

                Collections.swap(heap, parent, child);
                child = parent;
            }
        }

        Road removeMin() {
            Road answer = heap.get(0);
            Road last = heap.remove(heap.size() - 1);

            if (heap.size() > 0) {
                heap.set(0, last);
                int parent = 0;

                while (true) {
                    int left = parent * 2 + 1;
                    int right = parent * 2 + 2;
                    int smallest = parent;

                    if (left < heap.size()
                            && heap.get(left).distance < heap.get(smallest).distance) {
                        smallest = left;
                    }

                    if (right < heap.size()
                            && heap.get(right).distance < heap.get(smallest).distance) {
                        smallest = right;
                    }

                    if (smallest == parent) break;

                    Collections.swap(heap, parent, smallest);
                    parent = smallest;
                }
            }

            return answer;
        }

        boolean isEmpty() {
            return heap.size() == 0;
        }
    }

    static void addRoadsToHeap(int location, boolean[] visited, MinHeap heap) {
        for (int i = 0; i < roads.size(); i++) {
            Road r = roads.get(i);

            if (r.from == location && !visited[r.to]) {
                heap.add(r);
            } else if (r.to == location && !visited[r.from]) {
                heap.add(r);
            }
        }
    }

    static void fibrePlanner() {
        ArrayList<Road> sortedRoads = new ArrayList<Road>(roads);

        // Sort roads by distance for Kruskal
        Collections.sort(sortedRoads, new Comparator<Road>() {
            public int compare(Road a, Road b) {
                return Double.compare(a.distance, b.distance);
            }
        });

        UnionFind uf = new UnionFind(locations.size());
        double kruskalTotal = 0;
        int selected = 0;

        System.out.println("\nKRUSKAL ALGORITHM");

        for (int i = 0; i < sortedRoads.size(); i++) {
            Road r = sortedRoads.get(i);

            if (uf.union(r.from, r.to)) {
                System.out.println("Accepted: " + locationName(r.from) + " - "
                        + locationName(r.to) + " (connects two groups)");
                kruskalTotal = kruskalTotal + r.distance;
                selected++;
            } else {
                System.out.println("Rejected: " + locationName(r.from) + " - "
                        + locationName(r.to) + " (creates a cycle)");
            }
        }

        System.out.println("Kruskal total cable: " + kruskalTotal + " km");

        if (selected != locations.size() - 1) {
            System.out.println("City is disconnected. A spanning tree is not possible.");
            return;
        }

        int start = askLocation("Enter central office for Prim: ");
        if (start == -1) return;

        boolean[] visited = new boolean[locations.size()];
        MinHeap heap = new MinHeap();

        visited[start] = true;
        addRoadsToHeap(start, visited, heap);

        double primTotal = 0;
        selected = 0;

        System.out.println("\nPRIM ALGORITHM");

        while (!heap.isEmpty() && selected < locations.size() - 1) {
            Road r = heap.removeMin();

            int next;

            if (visited[r.from]) {
                next = r.to;
            } else {
                next = r.from;
            }

            if (!visited[next]) {
                visited[next] = true;
                primTotal = primTotal + r.distance;
                selected++;

                System.out.println("Selected: " + locationName(r.from)
                        + " - " + locationName(r.to));

                addRoadsToHeap(next, visited, heap);
            }
        }

        System.out.println("Prim total cable: " + primTotal + " km");

        if (Math.abs(primTotal - kruskalTotal) < 0.001) {
            System.out.println("Both algorithms give the same total.");
        } else {
            System.out.println("The totals are different. Check the graph.");
        }
    }
    static double[] dijkstra(int start, int blockedA, int blockedB, int[] parent) {
        int n = locations.size();
        double[] distance = new double[n];
        boolean[] visited = new boolean[n];

        Arrays.fill(distance, Double.POSITIVE_INFINITY);
        Arrays.fill(parent, -1);
        distance[start] = 0;

        for (int count = 0; count < n; count++) {
            int current = -1;
            for (int i = 0; i < n; i++) {
                if (!visited[i] && (current == -1 || distance[i] < distance[current])) {
                    current = i;
                }
            }

            if (current == -1 || distance[current] == Double.POSITIVE_INFINITY) {
                break;
            }

            visited[current] = true;
            for (int i = 0; i < roads.size(); i++) {
                Road r = roads.get(i);
                int neighbour = -1;

                if (r.from == current) neighbour = r.to;
                if (r.to == current) neighbour = r.from;

                if (neighbour == -1) continue;
                if ((current == blockedA && neighbour == blockedB)
                        || (current == blockedB && neighbour == blockedA)) {
                    continue;
                }

                double newDistance = distance[current] + r.distance;

                if (newDistance < distance[neighbour]) {
                    distance[neighbour] = newDistance;
                    parent[neighbour] = current;
                }
            }
        }

        return distance;
    }

    static void printRoute(int end, int[] parent) {
        ArrayList<Integer> path = new ArrayList<Integer>();
        int current = end;

        while (current != -1) {
            path.add(current);
            current = parent[current];
        }

        Collections.reverse(path);

        for (int i = 0; i < path.size(); i++) {
            if (i > 0) System.out.print(" -> ");
            System.out.print(locationName(path.get(i)));
        }
    }

    static void emergencyDispatch() {
        int emergency = askLocation("Enter emergency location: ");
        if (emergency == -1) return;

        int nearestHospital = -1;
        double shortestDistance = Double.POSITIVE_INFINITY;
        int[] bestParent = new int[locations.size()];
        for (int i = 0; i < locations.size(); i++) {
            if (locations.get(i).type == 'H') {
                int[] parent = new int[locations.size()];
                double[] distance = dijkstra(i, -1, -1, parent);

                if (distance[emergency] < shortestDistance) {
                    shortestDistance = distance[emergency];
                    nearestHospital = i;
                    bestParent = parent;
                }
            }
        }

        if (nearestHospital == -1 || shortestDistance == Double.POSITIVE_INFINITY) {
            System.out.println("Emergency location cannot be reached from a hospital.");
            return;
        }

        System.out.println("Nearest hospital: " + locationName(nearestHospital));
        System.out.print("Route: ");
        printRoute(emergency, bestParent);
        System.out.println("\nDistance: " + shortestDistance + " km");

        System.out.print("Do you want to close a road and check again? (y/n): ");
        String answer = input.nextLine();

        if (answer.equalsIgnoreCase("y")) {
            int a = askLocation("First end of road: ");
            int b = askLocation("Second end of road: ");

            if (a == -1 || b == -1 || !roadExists(a, b)) {
                System.out.println("Road not found.");
                return;
            }

            int[] newParent = new int[locations.size()];
            double[] newDistance = dijkstra(nearestHospital, a, b, newParent);

            if (newDistance[emergency] == Double.POSITIVE_INFINITY) {
                System.out.println("No route is available after closing this road.");
            } else {
                System.out.print("New route: ");
                printRoute(emergency, newParent);
                System.out.println("\nNew distance: " + newDistance[emergency] + " km");
                System.out.println("Distance change: "
                        + (newDistance[emergency] - shortestDistance) + " km");
            }
        }
    }

    static void fireStationPlanner() {
        int n = locations.size();

        double[][] distance = new double[n][n];
        int[][] next = new int[n][n];

       
        for (int i = 0; i < n; i++) {
            Arrays.fill(distance[i], Double.POSITIVE_INFINITY);
            Arrays.fill(next[i], -1);

            distance[i][i] = 0;
            next[i][i] = i;
        }

     
        for (int i = 0; i < roads.size(); i++) {
            Road r = roads.get(i);
            distance[r.from][r.to] = r.distance;
            distance[r.to][r.from] = r.distance;
            next[r.from][r.to] = r.to;
            next[r.to][r.from] = r.from;
        }

        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (distance[i][k] != Double.POSITIVE_INFINITY
                            && distance[k][j] != Double.POSITIVE_INFINITY
                            && distance[i][k] + distance[k][j] < distance[i][j]) {

                        distance[i][j] = distance[i][k] + distance[k][j];
                        next[i][j] = next[i][k];
                    }
                }
            }
        }

        // Display all-pairs shortest distance table
        System.out.println("\nSHORTEST DISTANCE TABLE");
        System.out.print("             ");

        for (int i = 0; i < n; i++) {
            System.out.print(locationName(i) + " ");
        }
        System.out.println();

        for (int i = 0; i < n; i++) {
            System.out.print(locationName(i) + " ");

            for (int j = 0; j < n; j++) {
                if (distance[i][j] == Double.POSITIVE_INFINITY) {
                    System.out.print("INF ");
                } else {
                    System.out.print(String.format("%.1f", distance[i][j]) + " ");
                }
            }

            System.out.println();
        }


        int start = askLocation("Path starting location: ");
        int end = askLocation("Path ending location: ");

        if (start != -1 && end != -1) {
            if (next[start][end] == -1) {
                System.out.println("No path exists.");
            } else {
                System.out.print("Shortest path: ");

                int current = start;
                System.out.print(locationName(current));

                while (current != end) {
                    current = next[current][end];
                    System.out.print(" -> " + locationName(current));
                }

                System.out.println("\nDistance: " + distance[start][end] + " km");
            }
        }


        int bestLocation = -1;
        double bestFarthestDistance = Double.POSITIVE_INFINITY;

        for (int i = 0; i < n; i++) {
            double farthestDistance = 0;

            for (int j = 0; j < n; j++) {
                if (distance[i][j] == Double.POSITIVE_INFINITY) {
                    farthestDistance = Double.POSITIVE_INFINITY;
                    break;
                }

                if (distance[i][j] > farthestDistance) {
                    farthestDistance = distance[i][j];
                }
            }

            if (farthestDistance < bestFarthestDistance) {
                bestFarthestDistance = farthestDistance;
                bestLocation = i;
            }
        }

        if (bestLocation == -1) {
            System.out.println("No single location can reach the whole city.");
        } else {
            System.out.println("Best fire station location: " + locationName(bestLocation));
            System.out.println("Farthest distance from it: " + bestFarthestDistance + " km");
        }
    }


    public static void main(String[] args) {
        try {
            String fileName = "data/city.txt";

            if (args.length > 0) {
                fileName = args[0];
            }

            loadCity(fileName);
        } catch (Exception e) {
            System.out.println("Could not read data/city.txt");
            System.out.println("Check that the data folder is inside the project.");
            return;
        }

        System.out.println("City loaded successfully.");
        System.out.println("Locations: " + locations.size());
        System.out.println("Roads: " + roads.size());

        while (true) {
            System.out.println("\n===== CITYNET: SMART CITY NETWORK PLANNER =====");
            System.out.println("1. Location Directory (Hashing)");
            System.out.println("2. City Map (Graph)");
            System.out.println("3. Network Check (BFS and DFS)");
            System.out.println("4. Fibre Network Planner (Kruskal and Prim)");
            System.out.println("5. Emergency Dispatch (Dijkstra)");
            System.out.println("6. Fire Station Planner (Floyd-Warshall)");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");

            String choice = input.nextLine();

            if (choice.equals("1")) {
                locationDirectory();
            } else if (choice.equals("2")) {
                cityMap();
            } else if (choice.equals("3")) {
                networkCheck();
            } else if (choice.equals("4")) {
                fibrePlanner();
            } else if (choice.equals("5")) {
                emergencyDispatch();
            } else if (choice.equals("6")) {
                fireStationPlanner();
            } else if (choice.equals("0")) {
                System.out.println("Program closed.");
                break;
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }
}
