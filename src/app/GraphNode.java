package app;

public class GraphNode {
    private final int id;
    private final double x;
    private final double y;
    private boolean visited;
    private int visitOrder = -1;
    private int distance = Integer.MAX_VALUE;
    private GraphNode prev = null;

    public GraphNode(int id, double x, double y) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.visited = false;
    }

    public enum State {
        UNVISITED,
        IN_QUEUE,
        VISITED
    }

    private State state = State.UNVISITED;

    public State getState() {
        return state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public int getId() {
        return id;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public boolean isVisited() {
        return visited;
    }

    public void setVisited(boolean visited) {
        this.visited = visited;
    }

    public int getVisitOrder() {
        return visitOrder;
    }

    public void setVisitOrder(int visitOrder) {
        this.visitOrder = visitOrder;
    }

    public int getDistance() {
        return distance;
    }

    public void setDistance(int distance) {
        this.distance = distance;
    }

    public GraphNode getPrev() {
        return prev;
    }

    public void setPrev(GraphNode prev) {
        this.prev = prev;
    }

}
