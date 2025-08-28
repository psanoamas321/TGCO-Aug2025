import java.util.*;

public class PizzaDeliveryRouter {

    // ------------------ Utilities ------------------
    static int manhattan(int[] p1, int[] p2) {
        return Math.abs(p1[0] - p2[0]) + Math.abs(p1[1] - p2[1]);
    }

    // Convert "HH:MM" string to minutes
    static int timeToMinutes(String time) {
        String[] parts = time.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }

    // Compute time-dependent cost for a single leg
    static double timeCost(int[] from, int[] to, int departureMinutes) {
        double cost = manhattan(from, to);
        int hour = departureMinutes / 60;

        // Example multipliers
        if (to[0] > 0 && hour >= 17 && hour < 19) cost *= 2.0;       // rush_east
        if (to[1] > 10 && hour >= 16 && hour < 18) cost *= 1.5;      // evening_north

        return cost;
    }

    // ------------------ Capacity-Constrained Routing ------------------
    public static int minPizzaCostWithCapacity(int[][] locations, int[] demands, int capacity) {
        int n = locations.length;
        boolean[] delivered = new boolean[n];
        int totalCost = 0;
        int tripNumber = 1;

        while (true) {
            int load = 0;
            List<Integer> tripIndices = new ArrayList<>();

            for (int i = 0; i < n; i++) {
                if (!delivered[i] && load + demands[i] <= capacity) {
                    load += demands[i];
                    tripIndices.add(i);
                    delivered[i] = true;
                }
            }

            if (tripIndices.isEmpty()) break;

            // Extract subset for this trip
            int[][] subset = new int[tripIndices.size()][2];
            for (int j = 0; j < tripIndices.size(); j++) {
                subset[j] = locations[tripIndices.get(j)];
            }

            int cost = tspCost(subset);
            totalCost += cost;

            // Print trip details
            System.out.print("Trip " + tripNumber + ": Depot -> ");
            for (int idx : tripIndices) {
                System.out.print("(" + locations[idx][0] + "," + locations[idx][1] + "," + demands[idx] + ") -> ");
            }
            System.out.println("Depot | Cost: " + cost);

            tripNumber++;
        }

        System.out.println("Total Minimum Cost: " + totalCost);
        return totalCost;
    }

    // Standard DP TSP for a given subset of points
    private static int tspCost(int[][] subset) {
        int n = subset.length;
        int[][] points = new int[n + 1][2];
        points[0] = new int[]{0, 0}; // depot
        for (int i = 0; i < n; i++) points[i] = subset[i];

        int[][] dist = new int[n + 1][n + 1];
        for (int i = 0; i <= n; i++)
            for (int j = 0; j <= n; j++)
                dist[i][j] = manhattan(points[i], points[j]);

        int fullMask = (1 << n) - 1;
        int[][] dp = new int[1 << n][n + 1];
        for (int[] row : dp) Arrays.fill(row, Integer.MAX_VALUE / 2);

        for (int i = 1; i <= n; i++) dp[1 << (i - 1)][i] = dist[0][i];

        for (int mask = 1; mask <= fullMask; mask++) {
            for (int i = 1; i <= n; i++) {
                if ((mask & (1 << (i - 1))) == 0) continue;
                int prevMask = mask ^ (1 << (i - 1));
                if (prevMask == 0) continue;
                for (int j = 1; j <= n; j++) {
                    if ((prevMask & (1 << (j - 1))) == 0) continue;
                    dp[mask][i] = Math.min(dp[mask][i], dp[prevMask][j] + dist[j][i]);
                }
            }
        }

        int ans = Integer.MAX_VALUE;
        for (int i = 1; i <= n; i++) ans = Math.min(ans, dp[fullMask][i] + dist[i][0]);
        return ans;
    }

    public static double minPizzaCostTimeDependent(int[][] locations, String startTime) {
        int n = locations.length;
        int[][] points = new int[n + 1][2];
        points[0] = new int[]{0, 0}; // depot
        for (int i = 0; i < n; i++) points[i + 1] = locations[i];

        int fullMask = (1 << n) - 1;
        double[][] dp = new double[1 << n][n + 1];
        for (double[] row : dp) Arrays.fill(row, Double.MAX_VALUE / 2);

        int startMinutes = timeToMinutes(startTime);

        // Base case: go directly from depot to each location
        for (int i = 1; i <= n; i++) {
            dp[1 << (i - 1)][i] = timeCost(points[0], points[i], startMinutes);
        }

        // DP transitions
        for (int mask = 1; mask <= fullMask; mask++) {
            for (int i = 1; i <= n; i++) {
                if ((mask & (1 << (i - 1))) == 0) continue; // i not in mask
                int prevMask = mask ^ (1 << (i - 1));
                if (prevMask == 0) continue;

                for (int j = 1; j <= n; j++) {
                    if ((prevMask & (1 << (j - 1))) == 0) continue; // j not in prevMask

                    // Correct departure time: cumulative minutes including multipliers
                    double prevTime = dp[prevMask][j];
                    int depMinutes = startMinutes + (int) prevTime;
                    double legCost = timeCost(points[j], points[i], depMinutes);
                    dp[mask][i] = Math.min(dp[mask][i], prevTime + legCost);
                }
            }
        }

        // Return to depot
        double ans = Double.MAX_VALUE;
        for (int i = 1; i <= n; i++) {
            int depMinutes = startMinutes + (int) dp[fullMask][i];
            double totalCost = dp[fullMask][i] + timeCost(points[i], points[0], depMinutes);
            ans = Math.min(ans, totalCost);
        }

        return ans;
    }


}
