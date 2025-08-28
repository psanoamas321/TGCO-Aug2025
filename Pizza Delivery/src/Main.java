import java.util.*;

class Point {
    int x, y, w;
    Point(int x, int y, int w) {
        this.x = x;
        this.y = y;
        this.w = w;
    }
    public String toString() {
        return "(" + x + ", " + y + ", " + w + ")";
    }
}



public class Main {
    public static int manhattan(int x1, int y1, int x2, int y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }

    public static void main(String[] args) {
        List<Point> points = Arrays.asList(
                new Point(5, -10, 3),
                new Point(-12, 8, 5),
                new Point(15, 20, 2),
                new Point(-8, -15, 7),
                new Point(25, -5, 4),
                new Point(-20, 18, 6),
                new Point(10, 30, 1),
                new Point(-30, -22, 8),
                new Point(18, 14, 2),
                new Point(-7, 28, 5)
        );
        int totalCost = 0;
        Point prev = new Point(0,0,0);
        for (Point point: points) {
            totalCost += manhattan(point.x, point.y, prev.x, prev.y);
            prev = point;
            System.out.println("running Cost:" + totalCost);
        }
        System.out.println("total in order cost:" + totalCost);

        List<List<Point>> groups = groupPoints(points, 10);

        int groupNum = 1;
        totalCost = 0;
//        for (List<Point> group : groups) {
//            int sum = group.stream().mapToInt(p -> p.w).sum();
//            int[][] locations = group.stream().map(p -> new int[]{p.x, p.y}).toArray(int[][]::new);
//            int cost = PizzaDeliveryRouter.minPizzaCost(locations);
//            totalCost += cost;
//            System.out.println("Group " + groupNum++ + " (sum=" + sum + "): " + group);
//            System.out.println("  Minimum travel cost: " + cost);
//        }
        System.out.println("Total groups: " + groups.size());
        System.out.println("Minimum travel cost: " + totalCost);

        //-------------------
        int[][] locations = {
                {5, -10}, {-12, 8}, {15, 20}, {-8, -15}, {25, -5},
                {-20, 18}, {10, 30}, {-30, -22}, {18, 14}, {-7, 28}
        };
        int[] demands = {3, 5, 2, 7, 4, 6, 1, 8, 2, 5};
        int capacity = 10;

        System.out.println("---- Capacity-Constrained Routing ----");
        PizzaDeliveryRouter.minPizzaCostWithCapacity(locations, demands, capacity);

        System.out.println("\n---- Time-Dependent TSP ----");
        String startTime = "16:30";
        double timeCost = PizzaDeliveryRouter.minPizzaCostTimeDependent(locations, startTime);
        System.out.println("Minimum time-dependent travel cost: " + timeCost);
    }

    public static List<List<Point>> groupPoints(List<Point> points, int maxSum) {
        points.sort((a, b) -> Integer.compare(b.w, a.w));

        List<List<Point>> groups = new ArrayList<>();
        List<Integer> groupWeights = new ArrayList<>();

        for (Point p : points) {
            boolean placed = false;
            for (int i = 0; i < groups.size(); i++) {
                if (groupWeights.get(i) + p.w <= maxSum) {
                    groups.get(i).add(p);
                    groupWeights.set(i, groupWeights.get(i) + p.w);
                    placed = true;
                    break;
                }
            }
            if (!placed) {
                List<Point> newGroup = new ArrayList<>();
                newGroup.add(p);
                groups.add(newGroup);
                groupWeights.add(p.w);
            }
        }
        return groups;
    }



}
