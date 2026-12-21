# CityNet – Smart City Network Planner

## Project Description
CityNet is a Java-based console application that manages and analyzes a city's road network. It helps users manage locations, explore road connections, find shortest routes, plan low-cost networks, and select the best location for a fire station using Data Structures and Algorithms.

## Technologies Used
- Java
- Eclipse IDE
- Data Structures and Algorithms

## Main Features
1. **Location Directory:** Search, add, and delete locations using Hashing.
2. **City Map:** Represent city locations and roads using Graphs.
3. **Network Check:** Explore the network using BFS and DFS.
4. **Fibre Network Planner:** Find minimum-cost connections using Kruskal and Prim.
5. **Emergency Dispatch:** Find shortest routes using Dijkstra.
6. **Fire Station Planner:** Find shortest distances using Floyd-Warshall and recommend a fire station location.

## Data Structures and Algorithms
- Hash Table
- Graph (Adjacency List and Matrix)
- Queue
- Union-Find
- Min-Heap
- BFS and DFS
- Kruskal and Prim Algorithms
- Dijkstra Algorithm
- Floyd-Warshall Algorithm

## Time Complexity
| Algorithm | Complexity |
|---|---|
| Hashing (Average Search/Insert) | O(1) |
| BFS and DFS | O(V + E) |
| Kruskal | O(E log E) |
| Prim (Project Implementation) | O(VE + E log E) |
| Dijkstra (Project Implementation) | O(V² + VE) |
| Floyd-Warshall | O(V³) |

## How to Run
1. Open the project in Eclipse.
2. Make sure `data/city.txt` exists.
3. Open `CityNet.java`.
4. Select **Run As then Java Application**.
5. Use the console menu to explore the modules.

## Conclusion
CityNet demonstrates the practical use of Data Structures and Algorithms for managing and planning a smart city's road network.

**Language:** Java  
**IDE:** Eclipse
