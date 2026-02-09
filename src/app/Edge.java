package app;

public class Edge {
    private final GraphNode from;
    private final GraphNode to;
    private final int weight;

    public Edge(GraphNode from, GraphNode to, int weight) {
        this.from = from;
        this.to = to;
        this.weight = weight;
    }

    public GraphNode getFrom() {
        return from;
    }

    public GraphNode getTo() {
        return to;
    }

    public int getWeight() {
        return weight;
    }
}
