package app;

import java.util.*;

public class DFSAlgorithm {

    private final Map<GraphNode, List<GraphNode>> adjList;
    private final Deque<GraphNode> stack = new ArrayDeque<>();
    private int visitCounter;

    public DFSAlgorithm(Map<GraphNode, List<GraphNode>> adjList) {
        this.adjList = adjList;
    }

    public void start(GraphNode start, List<GraphNode> allNodes) {
        for (GraphNode node : allNodes) {
            node.setState(GraphNode.State.UNVISITED);
            node.setVisitOrder(-1);
        }

        stack.clear();
        visitCounter = 1;

        start.setState(GraphNode.State.IN_QUEUE); // discovered
        stack.push(start);
    }

    public boolean step() {
        if (stack.isEmpty()) return false;

        GraphNode current = stack.pop();

        // If already visited, skip (important!)
        if (current.getState() == GraphNode.State.VISITED) {
            return true;
        }

        current.setState(GraphNode.State.VISITED);
        current.setVisitOrder(visitCounter++);

        // Push neighbors in reverse order so traversal looks natural
        List<GraphNode> neighbors = adjList.get(current);
        ListIterator<GraphNode> it = neighbors.listIterator(neighbors.size());

        while (it.hasPrevious()) {
            GraphNode neighbor = it.previous();
            if (neighbor.getState() == GraphNode.State.UNVISITED) {
                neighbor.setState(GraphNode.State.IN_QUEUE);
                stack.push(neighbor);
            }
        }
        return true;
    }
}
