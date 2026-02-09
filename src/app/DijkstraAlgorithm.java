package app;

import java.util.*;

public class DijkstraAlgorithm {

    private final Map<GraphNode, List<Edge>> adjList;
    private final PriorityQueue<GraphNode> pq;
    private GraphNode target;
    private int visitCounter;

    public DijkstraAlgorithm(Map<GraphNode, List<Edge>> adjList) {
        this.adjList = adjList;
        this.pq = new PriorityQueue<>(Comparator.comparingInt(GraphNode::getDistance));
    }

    public void start(GraphNode start, GraphNode target, List<GraphNode> allNodes) {
        this.target = target;

        for (GraphNode node : allNodes) {
            node.setState(GraphNode.State.UNVISITED);
            node.setVisitOrder(-1);
            node.setDistance(Integer.MAX_VALUE);
            node.setPrev(null);
        }

        pq.clear();
        visitCounter = 1;

        start.setDistance(0);
        start.setState(GraphNode.State.IN_QUEUE);
        pq.add(start);
    }

    // returns false when finished (target finalized or no nodes left)
    public boolean step() {
        if (pq.isEmpty()) return false;

        GraphNode current = pq.poll();

        // Skip stale pq entries
        if (current.getState() == GraphNode.State.VISITED) {
            return true;
        }

        current.setState(GraphNode.State.VISITED);
        current.setVisitOrder(visitCounter++);

        // Stop early when target is finalized
        if (current == target) {
            return false;
        }

        for (Edge e : adjList.getOrDefault(current, List.of())) {
            GraphNode neighbor = e.getTo();

            if (neighbor.getState() == GraphNode.State.VISITED) continue;
            if (current.getDistance() == Integer.MAX_VALUE) continue;

            int newDist = current.getDistance() + e.getWeight();
            if (newDist < neighbor.getDistance()) {
                neighbor.setDistance(newDist);
                neighbor.setPrev(current);
                neighbor.setState(GraphNode.State.IN_QUEUE);
                pq.add(neighbor);
            }
        }

        return true;
    }

    public List<GraphNode> buildPath(GraphNode start, GraphNode target) {
        if (target == start) return List.of(start);
        if (target.getPrev() == null) return List.of(); // no path

        List<GraphNode> path = new ArrayList<>();
        GraphNode cur = target;

        while (cur != null) {
            path.add(cur);
            if (cur == start) break;
            cur = cur.getPrev();
        }

        Collections.reverse(path);
        if (path.isEmpty() || path.get(0) != start) return List.of();
        return path;
    }
}
