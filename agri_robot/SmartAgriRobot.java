package mini_project;

import java.util.InputMismatchException;
import java.util.Scanner;
// -------------------------------------------
// Cell class – represents a single grid unit
// -------------------------------------------
class Cell {
int rowIndex, colIndex;
boolean hasCrop;
boolean hasObstacle;
boolean isSprayed;
Cell(int row, int col, boolean crop, boolean obstacle) {
this.rowIndex = row;
this.colIndex = col;
this.hasCrop = crop;
this.hasObstacle = obstacle;
this.isSprayed = false;
}
}
// -------------------------------------------
// Node class – used for custom Queue
// -------------------------------------------
class Node {
Cell cell;
Node next;
Node(Cell cell) {
this.cell = cell;
this.next = null;
}
}
// -------------------------------------------
// Queue (manual implementation for BFS)
// -------------------------------------------
class Queue {
Node front, rear;
Queue() { front = rear = null; }
boolean isEmpty() { return front == null; }
void enqueue(Cell cell) {
Node newNode = new Node(cell);
if (rear == null) front = rear = newNode;
else { rear.next = newNode; rear = newNode; }
}
Cell dequeue() {
if (front == null) return null;
Cell cell = front.cell;
front = front.next;
if (front == null) rear = null;
return cell;
}
}
// -------------------------------------------
// Field class – represents the agricultural field
// -------------------------------------------
class Field {
int totalRows, totalCols;
Cell[][] grid;
Field(int rows, int cols) {
totalRows = rows;
totalCols = cols;
grid = new Cell[rows][cols];
for (int i = 0; i < rows; i++)
for (int j = 0; j < cols; j++)
grid[i][j] = new Cell(i, j, false, false);
}
void setCrop(int row, int col) {
if (isValid(row, col)) grid[row][col].hasCrop = true;
}
void setObstacle(int row, int col) {
if (isValid(row, col)) grid[row][col].hasObstacle = true;
}
boolean isValid(int row, int col) {
return (row >= 0 && row < totalRows && col >= 0 && col < totalCols);
}
void markSprayed(int row, int col) {
if (grid[row][col].hasCrop && !grid[row][col].isSprayed) {
grid[row][col].isSprayed = true;
grid[row][col].hasCrop = false;
System.out.println(" Crop at (" + row + "," + col + ") sprayed successfully!");
}
}
boolean allSprayed() {
for (int i = 0; i < totalRows; i++)
for (int j = 0; j < totalCols; j++)
if (grid[i][j].hasCrop && !grid[i][j].isSprayed)
return false;
return true;
}
void displayField(int robotRow, int robotCol) {
System.out.println("\n=== FIELD STATUS ===");
for (int i = 0; i < totalRows; i++) {
for (int j = 0; j < totalCols; j++) {
if (i == robotRow && j == robotCol) System.out.print("🤖 ");
else if (grid[i][j].hasObstacle) System.out.print("⛔ ");
else if (grid[i][j].isSprayed) System.out.print("✅ ");
else if (grid[i][j].hasCrop) System.out.print("🌾 ");
else System.out.print("⬜ ");
}
System.out.println();
}
}
}
// -------------------------------------------
// Robot class – represents the sprayer robot
// -------------------------------------------
class Robot {
int currentRow, currentCol;
int batteryLevel = 100, chemicalLevel = 100;
Robot(int startRow, int startCol) {
this.currentRow = startRow;
this.currentCol = startCol;
}
void moveTo(int newRow, int newCol) {
currentRow = newRow;
currentCol = newCol;
batteryLevel -= 1;
}
void spray(Field field) {
try {
if (field.grid[currentRow][currentCol].hasCrop) {
if (chemicalLevel > 0) {
field.markSprayed(currentRow, currentCol);
chemicalLevel -= 2;
} else System.out.println("🧴 Chemical empty! Please refill.");
}
} catch (ArrayIndexOutOfBoundsException e) {
System.out.println("⚠️ Invalid spray position access: " + e.getMessage());
}
}
boolean hasBattery() { return batteryLevel > 10; }
boolean hasChemical() { return chemicalLevel > 5; }
void recharge() {
batteryLevel = 100;
System.out.println("🔋 Robot recharged!");
}
void refillChemical() {
chemicalLevel = 100;
System.out.println("🧴 Chemical refilled!");
}
}
// -------------------------------------------
// PathPlanner – handles BFS pathfinding
// -------------------------------------------
class PathPlanner {
Field field;
int[][] directions = {{-1,0},{1,0},{0,-1},{0,1}};
int[][] parentRow, parentCol;
PathPlanner(Field field) { this.field = field; }
void initializeParentMatrix() {
parentRow = new int[field.totalRows][field.totalCols];
parentCol = new int[field.totalRows][field.totalCols];
for (int i = 0; i < field.totalRows; i++)
for (int j = 0; j < field.totalCols; j++) {
parentRow[i][j] = -1;
parentCol[i][j] = -1;
}
}
int[][] findShortestPath(int startRow, int startCol, int targetRow, int targetCol) {
try {
boolean[][] visited = new boolean[field.totalRows][field.totalCols];
initializeParentMatrix();
Queue queue = new Queue();
queue.enqueue(field.grid[startRow][startCol]);
visited[startRow][startCol] = true;
while (!queue.isEmpty()) {
Cell currentCell = queue.dequeue();
if (currentCell.rowIndex == targetRow && currentCell.colIndex == targetCol)
break;
for (int[] direction : directions) {
int nextRow = currentCell.rowIndex + direction[0];
int nextCol = currentCell.colIndex + direction[1];
if (field.isValid(nextRow, nextCol) && !visited[nextRow][nextCol] &&
!field.grid[nextRow][nextCol].hasObstacle) {
visited[nextRow][nextCol] = true;
parentRow[nextRow][nextCol] = currentCell.rowIndex;
parentCol[nextRow][nextCol] = currentCell.colIndex;
queue.enqueue(field.grid[nextRow][nextCol]);
}
}
}
int[][] path = new int[field.totalRows * field.totalCols][2];
int pathLength = 0;
int currRow = targetRow, currCol = targetCol;
while (currRow != -1 && currCol != -1) {
path[pathLength][0] = currRow;
path[pathLength][1] = currCol;
pathLength++;
int prevRow = parentRow[currRow][currCol];
int prevCol = parentCol[currRow][currCol];
currRow = prevRow;
currCol = prevCol;
}
int[][] reversedPath = new int[pathLength][2];
for (int i = 0; i < pathLength; i++)
reversedPath[i] = path[pathLength - i - 1];
return reversedPath;
} catch (Exception e) {
System.out.println("⚠️ Error in pathfinding: " + e.getMessage());
return new int[0][0];
}
}
int[] findNearestCrop(Robot robot) {
try {
boolean[][] visited = new boolean[field.totalRows][field.totalCols];
Queue queue = new Queue();
queue.enqueue(field.grid[robot.currentRow][robot.currentCol]);
visited[robot.currentRow][robot.currentCol] = true;
while (!queue.isEmpty()) {
Cell currentCell = queue.dequeue();
if (field.grid[currentCell.rowIndex][currentCell.colIndex].hasCrop &&
!field.grid[currentCell.rowIndex][currentCell.colIndex].isSprayed)
return new int[]{currentCell.rowIndex, currentCell.colIndex};
for (int[] direction : directions) {
int nextRow = currentCell.rowIndex + direction[0];
int nextCol = currentCell.colIndex + direction[1];
if (field.isValid(nextRow, nextCol) && !visited[nextRow][nextCol] &&
!field.grid[nextRow][nextCol].hasObstacle) {
visited[nextRow][nextCol] = true;
queue.enqueue(field.grid[nextRow][nextCol]);
}
}
}
} catch (Exception e) {
System.out.println("⚠️ Error finding nearest crop: " + e.getMessage());
}
return null;
}
}
// -------------------------------------------
// Simulator – controls the whole simulation flow
// -------------------------------------------
class Simulator {
Field field;
Robot robot;
PathPlanner pathPlanner;
int cropsSprayedCount = 0;
long totalSprayingTime = 0;
Simulator(Field field, Robot robot, PathPlanner planner) {
this.field = field;
this.robot = robot;
this.pathPlanner = planner;
}
void runSimulation() {
try {
int stepCount = 1;
System.out.println("\n=== SMART AGRI SPRAYING SIMULATION STARTED ===");
while (!field.allSprayed()) {
System.out.println("\n--- Step " + stepCount + " ---");
if (!robot.hasBattery()) robot.recharge();
if (!robot.hasChemical()) robot.refillChemical();
int[] cropPosition = pathPlanner.findNearestCrop(robot);
if (cropPosition == null) {
System.out.println("✅ No more crops left to spray!");
break;
}
long startTime = System.nanoTime();
int[][] path = pathPlanner.findShortestPath(robot.currentRow, robot.currentCol, cropPosition[0],
cropPosition[1]);
System.out.println("🚜 Moving to crop at (" + cropPosition[0] + "," + cropPosition[1] + ")");
for (int i = 0; i < path.length; i++) {
int row = path[i][0], col = path[i][1];
robot.moveTo(row, col);
field.displayField(robot.currentRow, robot.currentCol);
try { Thread.sleep(200); } catch (InterruptedException ignored) {}
}
robot.spray(field);
long endTime = System.nanoTime();
long timeTaken = (endTime - startTime) / 1_000_000;
cropsSprayedCount++;
totalSprayingTime += timeTaken;
System.out.println("⏱ Time for this crop: " + timeTaken + " ms");
System.out.println("🌾 Total Crops Sprayed: " + cropsSprayedCount);
System.out.println("🔋 Battery: " + robot.batteryLevel + "% | 🧴 Chemical: " +
robot.chemicalLevel + "%");
stepCount++;
}
System.out.println("\n=== SIMULATION COMPLETE ===");
System.out.println("🌾 Total Crops Sprayed: " + cropsSprayedCount);
System.out.println("🕒 Total Time Taken: " + totalSprayingTime + " ms");
System.out.println("⚡ Battery Remaining: " + robot.batteryLevel + "%");
System.out.println("🧴 Chemical Remaining: " + robot.chemicalLevel + "%");
} catch (Exception e) {
System.out.println("⚠️ Simulation error: " + e.getMessage());
}
}
}

public class Dsa {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		Scanner scanner = new Scanner(System.in);
		try {
		// -----------------------------------------------------
		// Step 1: Crop and Fertilizer Setup
		// -----------------------------------------------------
		System.out.print("Enter number of crop types: ");
		int n = scanner.nextInt();
		scanner.nextLine(); // consume newline
		String[] crops = new String[n];
		String[] fertilizers = new String[n];
		double[] quantities = new double[n];
		for (int i = 0; i < n; i++) {
		System.out.println("\nCrop #" + (i + 1) + " details:");
		System.out.print("Enter crop name: ");
		crops[i] = scanner.nextLine();
		System.out.print("Enter fertilizer name used for " + crops[i] + ": ");
		fertilizers[i] = scanner.nextLine();
		System.out.print("Enter fertilizer quantity (in kg or L): ");
		quantities[i] = scanner.nextDouble();
		scanner.nextLine(); // consume newline
		}
		// -----------------------------------------------------
		// Step 2: Field Setup
		// -----------------------------------------------------
		System.out.print("\nEnter field size (rows cols): ");
		int totalRows = scanner.nextInt(), totalCols = scanner.nextInt();
		Field field = new Field(totalRows, totalCols);
		// -----------------------------------------------------
		// Step 3: Crop Input
		// -----------------------------------------------------
		System.out.println("\nAvailable crops:");
		for (int i = 0; i < n; i++) {
		System.out.println((i + 1) + ". " + crops[i] + " (Fertilizer: " + fertilizers[i] + ", Qty: " + quantities[i] +
		")");
		}
		System.out.println("\nChoose crop input mode:");
		System.out.println("1. Enter individual crop positions");
		System.out.println("2. Enter rectangular crop range (startRow startCol endRow endCol)");
		System.out.print("Enter choice: ");
		int cropModeChoice = scanner.nextInt();
		int selectedCropIndex;
		System.out.print("Select which crop to plant (enter crop number): ");
		selectedCropIndex = scanner.nextInt() - 1;
		if (selectedCropIndex < 0 || selectedCropIndex >= n) {
		System.out.println("❌ Invalid crop selection! Defaulting to " + crops[0]);
		selectedCropIndex = 0;
		}
		String selectedCrop = crops[selectedCropIndex];
		String selectedFert = fertilizers[selectedCropIndex];
		double selectedQty = quantities[selectedCropIndex];
		if (cropModeChoice == 1) {
		System.out.print("Enter number of crops: ");
		int numCrops = scanner.nextInt();
		for (int i = 0; i < numCrops; i++) {
		System.out.print("Enter crop position (row col): ");
		int cropRow = scanner.nextInt();
		int cropCol = scanner.nextInt();
		if (field.isValid(cropRow, cropCol)) {
		field.setCrop(cropRow, cropCol);
		System.out.println("🌾 " + selectedCrop + " planted with " + selectedFert + " (" +
		selectedQty + " units)");
		} else {
		System.out.println("❌ Invalid crop position (" + cropRow + "," + cropCol + ") - ignored.");
		}
		}
		} else if (cropModeChoice == 2) {
		System.out.print("Enter crop range (startRow startCol endRow endCol): ");
		int cropStartRow = scanner.nextInt();
		int cropStartCol = scanner.nextInt();
		int cropEndRow = scanner.nextInt();
		int cropEndCol = scanner.nextInt();
		int r1 = Math.min(cropStartRow, cropEndRow);
		int r2 = Math.max(cropStartRow, cropEndRow);
		int c1 = Math.min(cropStartCol, cropEndCol);
		int c2 = Math.max(cropStartCol, cropEndCol);
		for (int r = r1; r <= r2; r++) {
		for (int c = c1; c <= c2; c++) {
		if (field.isValid(r, c)) field.setCrop(r, c);
		}
		}
		System.out.println("🌾 " + selectedCrop + " set from (" + r1 + "," + c1 + ") to (" + r2 + "," + c2 +
		")");
		System.out.println("🧴 Using fertilizer: " + selectedFert + " (" + selectedQty + " units)");
		} else {
		System.out.println("❌ Invalid crop input mode!");
		}
		// -----------------------------------------------------
		// Step 4: Obstacle Input (same as before)
		// -----------------------------------------------------
		System.out.println("\nChoose obstacle input mode:");
		System.out.println("1. Enter individual obstacle positions");
		System.out.println("2. Enter rectangular obstacle range (startRow startCol endRow endCol)");
		System.out.print("Enter choice: ");
		int obsModeChoice = scanner.nextInt();
		if (obsModeChoice == 1) {
		System.out.print("Enter number of obstacles: ");
		int numObstacles = scanner.nextInt();
		for (int i = 0; i < numObstacles; i++) {
		System.out.print("Enter obstacle position (row col): ");
		int obsRow = scanner.nextInt();
		int obsCol = scanner.nextInt();
		if (field.isValid(obsRow, obsCol)) field.setObstacle(obsRow, obsCol);
		else System.out.println("❌ Invalid obstacle position (" + obsRow + "," + obsCol + ") -ignored.");
		}
		} else if (obsModeChoice == 2) {
		System.out.print("Enter obstacle range (startRow startCol endRow endCol): ");
		int obsStartRow = scanner.nextInt();
		int obsStartCol = scanner.nextInt();
		int obsEndRow = scanner.nextInt();
		int obsEndCol = scanner.nextInt();
		int or1 = Math.min(obsStartRow, obsEndRow);
		int or2 = Math.max(obsStartRow, obsEndRow);
		int oc1 = Math.min(obsStartCol, obsEndCol);
		int oc2 = Math.max(obsStartCol, obsEndCol);
		for (int r = or1; r <= or2; r++) {
		for (int c = oc1; c <= oc2; c++) {
		if (field.isValid(r, c)) field.setObstacle(r, c);
		}
		}
		System.out.println("⛔ Obstacles set from (" + or1 + "," + oc1 + ") to (" + or2 + "," + oc2 + ")");
		}
		// -----------------------------------------------------
		// Step 5: Robot
		// -----------------------------------------------------
		System.out.print("\nEnter robot starting position (row col): ");
		int robotRow = scanner.nextInt(), robotCol = scanner.nextInt();
		if (!field.isValid(robotRow, robotCol)) {
		System.out.println("❌ Invalid robot start position. Setting robot to (0,0) by default.");
		robotRow = 0; robotCol = 0;
		}
		Robot robot = new Robot(robotRow, robotCol);
		PathPlanner pathPlanner = new PathPlanner(field);
		Simulator simulator = new Simulator(field, robot, pathPlanner);
		int choice;
		do {
		System.out.println("\n===== MENU =====");
		System.out.println("1. Display Field");
		System.out.println("2. Run Simulation");
		System.out.println("3. Recharge Robot");
		System.out.println("4. Refill Chemical");
		System.out.println("5. Exit");
		System.out.print("Enter choice: ");
		choice = scanner.nextInt();
		switch (choice) {
		case 1 -> field.displayField(robot.currentRow, robot.currentCol);
		case 2 -> simulator.runSimulation();
		case 3 -> robot.recharge();
		case 4 -> robot.refillChemical();
		case 5 -> System.out.println("Exiting...");
		default -> System.out.println("Invalid choice!");
		}
		} while (choice != 5);
		} catch (InputMismatchException e) {
		System.out.println("⚠️ Invalid input. Please restart and enter numeric values only.");
		} catch (Exception e) {
		System.out.println("⚠️ Unexpected error: " + e.getMessage());
		} finally {
		System.out.println("Robot turned off!!");
		}

	}

}
