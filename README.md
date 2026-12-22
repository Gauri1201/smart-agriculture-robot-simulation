# Smart Agriculture Spraying Robot Simulation

A Java-based console simulation of an autonomous agricultural robot that navigates a 2D grid field to spray crops while avoiding obstacles and managing battery and chemical levels.

## Key Features
- **Autonomous Pathfinding (BFS):** Finds the nearest unsprayed crop and computes the shortest path around obstacles using Breadth-First Search.
- **Custom Queue Implementation:** Uses a manually built linked-list `Queue` and `Node` structure (no built-in Java collections used for traversal).
- **Resource Management:** Tracks robot battery and chemical levels with automatic recharge and refill thresholds during simulation.
- **Flexible Field Setup:** Supports individual or rectangular-range placement for crops and obstacles, with input validation and bounds checking.
- **Live Console Visualization:** Displays the grid step-by-step using emoji markers (🤖 Robot, 🌾 Crop, ✅ Sprayed, ⛔ Obstacle, ⬜ Empty).

## Project Structure
- `Cell`: Represents a single grid unit (crop, obstacle, sprayed status).
- `Node` & `Queue`: Custom linked-list queue for BFS traversal.
- `Field`: Manages the 2D grid, validation, and console display.
- `Robot`: Handles movement, spraying, battery, and chemical tracking.
- `PathPlanner`: Implements BFS (`findNearestCrop` and `findShortestPath`).
- `Simulator`: Runs the simulation loop and tracks execution metrics.
- `Dsa`: CLI menu and user input handling.

## How to Run
```bash
javac mini_project/Dsa.java
java mini_project.Dsa
