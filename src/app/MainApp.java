package app;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.*;

public class MainApp extends Application {

    private final List<GraphNode> nodes = new ArrayList<>();
    private final List<Edge> edges = new ArrayList<>();

    // For BFS/DFS (unweighted)
    private final Map<GraphNode, List<GraphNode>> adjList = new HashMap<>();

    // For Dijkstra (weighted)
    private final Map<GraphNode, List<Edge>> weightedAdjList = new HashMap<>();

    private BFSAlgorithm bfs;
    private DFSAlgorithm dfs;
    private DijkstraAlgorithm dijkstra;

    // HUD / status text
    private String statusLine1 = "Keys: B = BFS | D = DFS | J = Dijkstra";
    private String statusLine2 = "Click to select: START (purple) then TARGET (red)";
    private String dijkstraResultLine = ""; // filled when Dijkstra finishes

    private Timeline timeline;

    // Click-selected endpoints for Dijkstra
    private GraphNode startNode = null;
    private GraphNode targetNode = null;

    // Shortest path after Dijkstra finishes
    private List<GraphNode> shortestPath = new ArrayList<>();

    @Override
    public void start(Stage stage) {
        Canvas canvas = new Canvas(800, 600);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        createGraph();
        draw(gc);

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root);

        // Key controls
        scene.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case B -> runBFS(gc);
                case D -> runDFS(gc);
                case J -> runDijkstra(gc); // requires start+target clicks
            }
        });

        // Mouse: select start then target (third click resets start)
        scene.setOnMouseClicked(e -> {
            GraphNode clicked = findNodeAt(e.getX(), e.getY());
            if (clicked == null)
                return;

            // Reset any previous path highlight when changing endpoints
            shortestPath = new ArrayList<>();

            if (startNode == null) {
                startNode = clicked;
                targetNode = null;
            } else if (targetNode == null && clicked != startNode) {
                targetNode = clicked;
            } else {
                // Third click: set new start, clear target
                startNode = clicked;
                targetNode = null;
            }
            dijkstraResultLine = "";

            draw(gc);
        });

        stage.setTitle("Graph Visualizer");
        stage.setScene(scene);
        stage.show();
    }

    private void createGraph() {
        nodes.clear();
        edges.clear();
        adjList.clear();
        weightedAdjList.clear();

        GraphNode n1 = new GraphNode(1, 400, 100);

        GraphNode n2 = new GraphNode(2, 250, 200);
        GraphNode n3 = new GraphNode(3, 550, 200);

        GraphNode n4 = new GraphNode(4, 150, 300);
        GraphNode n5 = new GraphNode(5, 350, 300);
        GraphNode n6 = new GraphNode(6, 650, 300);

        GraphNode n7 = new GraphNode(7, 500, 420);

        nodes.addAll(List.of(n1, n2, n3, n4, n5, n6, n7));

        // Weighted edges (UNDIRECTED) for drawing + Dijkstra
        addUndirectedWeightedEdge(n1, n2, 2);
        addUndirectedWeightedEdge(n1, n3, 5);
        addUndirectedWeightedEdge(n2, n4, 1);
        addUndirectedWeightedEdge(n2, n5, 3);
        addUndirectedWeightedEdge(n3, n6, 2);
        addUndirectedWeightedEdge(n5, n7, 2);
        addUndirectedWeightedEdge(n6, n7, 1);

        // Unweighted adjacency list for BFS/DFS (UNDIRECTED)
        adjList.put(n1, List.of(n2, n3));

        adjList.put(n2, List.of(n1, n4, n5));
        adjList.put(n3, List.of(n1, n6));

        adjList.put(n4, List.of(n2));
        adjList.put(n5, List.of(n2, n7));
        adjList.put(n6, List.of(n3, n7));

        adjList.put(n7, List.of(n5, n6));

        bfs = new BFSAlgorithm(adjList);
        dfs = new DFSAlgorithm(adjList);
        dijkstra = new DijkstraAlgorithm(weightedAdjList);

        // Default selections (optional): none
        startNode = null;
        targetNode = null;
        shortestPath = new ArrayList<>();
    }

    // Adds one undirected edge for drawing, and two directed edges for Dijkstra
    // adjacency
    private void addUndirectedWeightedEdge(GraphNode a, GraphNode b, int w) {
        // For drawing: store a single edge
        edges.add(new Edge(a, b, w));

        // For Dijkstra: store both directions in adjacency list
        weightedAdjList.computeIfAbsent(a, k -> new ArrayList<>()).add(new Edge(a, b, w));
        weightedAdjList.computeIfAbsent(b, k -> new ArrayList<>()).add(new Edge(b, a, w));
    }

    private void stopTimelineIfRunning() {
        if (timeline != null)
            timeline.stop();
    }

    private void runBFS(GraphicsContext gc) {
        stopTimelineIfRunning();
        clearDijkstraSelectionAndResult();
        shortestPath = new ArrayList<>(); // clear any highlighted shortest path

        bfs.start(nodes.get(0), nodes); // still starts from node 1 for now

        timeline = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {
                    boolean running = bfs.step();
                    draw(gc);
                    if (!running)
                        timeline.stop();
                }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void runDFS(GraphicsContext gc) {
        stopTimelineIfRunning();
        clearDijkstraSelectionAndResult();
        shortestPath = new ArrayList<>();

        dfs.start(nodes.get(0), nodes); // still starts from node 1 for now

        timeline = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {
                    boolean running = dfs.step();
                    draw(gc);
                    if (!running)
                        timeline.stop();
                }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void runDijkstra(GraphicsContext gc) {
        if (startNode == null || targetNode == null) {
            System.out.println("Click a START node, then click a TARGET node, then press J.");
            return;
        }

        stopTimelineIfRunning();
        shortestPath = new ArrayList<>();

        dijkstra.start(startNode, targetNode, nodes);

        timeline = new Timeline(
                new KeyFrame(Duration.seconds(1), e -> {
                    boolean running = dijkstra.step();
                    draw(gc);

                    if (!running) {
                        timeline.stop();
                        shortestPath = dijkstra.buildPath(startNode, targetNode);

                        if (shortestPath.isEmpty()) {
                            dijkstraResultLine = "Dijkstra result: No path found.";
                        } else {
                            int cost = targetNode.getDistance();
                            dijkstraResultLine = "Dijkstra result: Shortest path cost = " + cost;
                        }

                        draw(gc);
                    }
                }));

        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void clearDijkstraSelectionAndResult() {
        startNode = null;
        targetNode = null;
        shortestPath = new ArrayList<>();
        dijkstraResultLine = "";
    }

    private GraphNode findNodeAt(double x, double y) {
        double r = 15; // radius
        for (GraphNode node : nodes) {
            double cx = node.getX() + r;
            double cy = node.getY() + r;
            double dx = x - cx;
            double dy = y - cy;
            if (dx * dx + dy * dy <= r * r) {
                return node;
            }
        }
        return null;
    }

    private boolean edgeOnShortestPath(Edge edge) {
        if (shortestPath == null || shortestPath.size() < 2)
            return false;

        for (int i = 0; i < shortestPath.size() - 1; i++) {
            GraphNode a = shortestPath.get(i);
            GraphNode b = shortestPath.get(i + 1);

            // edges list is undirected for drawing: match either direction
            if ((edge.getFrom() == a && edge.getTo() == b) || (edge.getFrom() == b && edge.getTo() == a)) {
                return true;
            }
        }
        return false;
    }

    private void draw(GraphicsContext gc) {
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, 800, 600);

        // ---- HUD / Guide text ----
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("System", FontWeight.BOLD, 14));
        gc.fillText(statusLine1, 10, 20);
        gc.fillText(statusLine2, 10, 40);

        if (startNode != null) {
            gc.fillText("START: Node " + startNode.getId(), 10, 60);
        } else {
            gc.fillText("START: (click a node)", 10, 60);
        }

        if (targetNode != null) {
            gc.fillText("TARGET: Node " + targetNode.getId(), 10, 80);
        } else {
            gc.fillText("TARGET: (click a different node)", 10, 80);
        }

        if (!dijkstraResultLine.isEmpty()) {
            gc.fillText(dijkstraResultLine, 10, 100);
        }

        // Draw edges (highlight shortest path in red)
        for (Edge edge : edges) {
            if (edgeOnShortestPath(edge)) {
                gc.setStroke(Color.RED);
                gc.setLineWidth(4);
            } else {
                gc.setStroke(Color.GRAY);
                gc.setLineWidth(2);
            }

            gc.strokeLine(
                    edge.getFrom().getX() + 15,
                    edge.getFrom().getY() + 15,
                    edge.getTo().getX() + 15,
                    edge.getTo().getY() + 15);

            // Draw edge weights
            gc.setFill(Color.WHITE);
            double mx = ((edge.getFrom().getX() + edge.getTo().getX()) / 2) + 10;
            double my = ((edge.getFrom().getY() + edge.getTo().getY()) / 2) + 10;
            gc.fillText(String.valueOf(edge.getWeight()), mx, my);
        }

        // Draw nodes
        for (GraphNode node : nodes) {

            // Base color by traversal state
            switch (node.getState()) {
                case UNVISITED -> gc.setFill(Color.DODGERBLUE);
                case IN_QUEUE -> gc.setFill(Color.YELLOW);
                case VISITED -> gc.setFill(Color.GREEN);
            }

            // Override color for start/target so endpoints are always obvious
            if (node == startNode)
                gc.setFill(Color.PURPLE);
            if (node == targetNode)
                gc.setFill(Color.RED);

            gc.fillOval(node.getX(), node.getY(), 30, 30);

            // Visit order (center) - you currently draw it only when VISITED
            if (node.getState() == GraphNode.State.VISITED) {
                gc.setFill(Color.BLACK);
                gc.fillText(
                        String.valueOf(node.getVisitOrder()),
                        node.getX() + 12,
                        node.getY() + 20);
            }
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
