package app;

import java.util.*;

public class BFSAlgorithm {

    private int visitCounter;
    private final Map<GraphNode, List<GraphNode>> adjList;
    private final Queue<GraphNode> queue = new LinkedList<>();

    public BFSAlgorithm(Map<GraphNode, List<GraphNode>> adjList) {
        this.adjList = adjList;
    }

    // Initialize BFS
    public void start(GraphNode start, List<GraphNode> allNodes) {
        for (GraphNode node : allNodes) {
            node.setState(GraphNode.State.UNVISITED);
            node.setVisitOrder(-1);
        }

        queue.clear();
        visitCounter = 1;

        start.setState(GraphNode.State.IN_QUEUE);
        queue.add(start);
    }

    // One BFS step (used for animation)
    public boolean step() {
        if (queue.isEmpty())
            return false;

        GraphNode current = queue.poll();
        current.setState(GraphNode.State.VISITED);
        current.setVisitOrder(visitCounter++);

        for (GraphNode neighbor : adjList.get(current)) {
            if (neighbor.getState() == GraphNode.State.UNVISITED) {
                neighbor.setState(GraphNode.State.IN_QUEUE);
                queue.add(neighbor);
            }
        }
        return true;
    }

}
