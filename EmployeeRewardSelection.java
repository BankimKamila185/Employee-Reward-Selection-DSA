import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * Case Study No. 77: Employee Reward Selection (CO2 | Tree DP)
 *
 * Problem:
 * Given a company hierarchy modeled as a rooted tree where each employee has a
 * nonnegative reward value, select a subset of employees to maximize total reward
 * such that no two selected employees have a direct manager-report relationship.
 *
 * Approach:
 * Tree Dynamic Programming (Maximum Weight Independent Set on a Tree).
 * For each employee u:
 *   dp[u][1] = maximum reward in u's subtree if u IS included.
 *   dp[u][0] = maximum reward in u's subtree if u IS excluded.
 */
public class EmployeeRewardSelection {

    static class Result {
        long maxReward;
        List<Integer> selectedEmployees;
        long[][] dp;

        Result(long maxReward, List<Integer> selectedEmployees, long[][] dp) {
            this.maxReward = maxReward;
            this.selectedEmployees = selectedEmployees;
            this.dp = dp;
        }
    }

    /**
     * Computes the include/exclude DP states for the subtree rooted at u.
     *
     * @param u        Current employee (node)
     * @param children Adjacency list of direct reports for each manager
     * @param rewards  Nonnegative reward values for each employee
     * @param dp       DP table where dp[u][0] = exclude u, dp[u][1] = include u
     */
    private static void computeDP(int u, List<List<Integer>> children, long[] rewards, long[][] dp) {
        // Base/initial states for node u
        dp[u][0] = 0;          // u is excluded
        dp[u][1] = rewards[u]; // u is included

        // Combine child states
        for (int v : children.get(u)) {
            computeDP(v, children, rewards, dp);

            // If u is excluded, each direct report v can either be included or excluded
            dp[u][0] += Math.max(dp[v][0], dp[v][1]);

            // If u is included, direct report v MUST be excluded
            dp[u][1] += dp[v][0];
        }
    }

    /**
     * Recovers the set of selected employees by backtracking top-down from the root.
     *
     * @param u          Current employee (node)
     * @param canInclude True if u is allowed to be included (parent was excluded)
     * @param children   Adjacency list of direct reports
     * @param dp         Populated DP table
     * @param selected   Output list of selected employee IDs
     */
    private static void recoverSelection(int u, boolean canInclude, List<List<Integer>> children,
                                         long[][] dp, List<Integer> selected) {
        boolean includeU = canInclude && (dp[u][1] > dp[u][0]);

        if (includeU) {
            selected.add(u);
            // Since u is included, none of its direct reports can be included
            for (int v : children.get(u)) {
                recoverSelection(v, false, children, dp, selected);
            }
        } else {
            // Since u is excluded, each direct report is free to choose its optimal state
            for (int v : children.get(u)) {
                recoverSelection(v, true, children, dp, selected);
            }
        }
    }

    /**
     * Solves the Employee Reward Selection problem for a given rooted tree.
     *
     * @param n        Number of employees (indexed 0 to n - 1)
     * @param root     Root employee ID (CEO / top-level manager)
     * @param children Directed adjacency list (manager -> direct reports)
     * @param rewards  Array of nonnegative rewards
     * @return Result containing maximum reward, selected employees, and DP table
     */
    public static Result solve(int n, int root, List<List<Integer>> children, long[] rewards) {
        if (n == 0) {
            return new Result(0, Collections.emptyList(), new long[0][2]);
        }

        long[][] dp = new long[n][2];
        computeDP(root, children, rewards, dp);

        long maxReward = Math.max(dp[root][0], dp[root][1]);
        List<Integer> selected = new ArrayList<>();
        recoverSelection(root, true, children, dp, selected);
        Collections.sort(selected);

        return new Result(maxReward, selected, dp);
    }

    private static int countReachable(int u, List<List<Integer>> children, boolean[] visited) {
        if (visited[u]) {
            return 0;
        }
        visited[u] = true;
        int count = 1;
        for (int v : children.get(u)) {
            count += countReachable(v, children, visited);
        }
        return count;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Employee Reward Selection (Tree DP) ===");
        System.out.print("Enter number of employees (N): ");
        if (!scanner.hasNextInt()) {
            System.out.println("Invalid input: expected integer N.");
            return;
        }
        int n = scanner.nextInt();

        if (n < 0) {
            System.out.println("Invalid input: number of employees cannot be negative.");
            return;
        }
        if (n == 0) {
            System.out.println("\n--- Output ---");
            System.out.println("Maximum Reward: 0");
            System.out.println("Valid Selection: [] (No employees)");
            return;
        }

        long[] rewards = new long[n];
        System.out.println("Enter nonnegative reward for each employee (0 to " + (n - 1) + "):");
        for (int i = 0; i < n; i++) {
            if (!scanner.hasNextLong()) {
                System.out.println("Invalid input: expected reward value for employee " + i + ".");
                return;
            }
            rewards[i] = scanner.nextLong();
            if (rewards[i] < 0) {
                System.out.println("Invalid input: reward values must be nonnegative.");
                return;
            }
        }

        List<List<Integer>> children = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            children.add(new ArrayList<>());
        }

        boolean[] hasManager = new boolean[n];
        if (n > 1) {
            System.out.println("Enter " + (n - 1) + " manager-report pairs (managerID reportID):");
            for (int i = 0; i < n - 1; i++) {
                if (!scanner.hasNextInt()) {
                    System.out.println("Invalid input: expected manager and report IDs.");
                    return;
                }
                int manager = scanner.nextInt();
                if (!scanner.hasNextInt()) {
                    System.out.println("Invalid input: expected report ID.");
                    return;
                }
                int report = scanner.nextInt();

                if (manager < 0 || manager >= n || report < 0 || report >= n || manager == report) {
                    System.out.println("Invalid edge: (" + manager + ", " + report + ")");
                    return;
                }
                if (hasManager[report]) {
                    System.out.println("Invalid hierarchy: employee " + report + " has multiple managers.");
                    return;
                }
                children.get(manager).add(report);
                hasManager[report] = true;
            }
        }

        // Identify the root (employee with no manager)
        int root = -1;
        int rootCount = 0;
        for (int i = 0; i < n; i++) {
            if (!hasManager[i]) {
                root = i;
                rootCount++;
            }
        }

        if (rootCount != 1) {
            System.out.println("Invalid hierarchy: tree must have exactly one root (found " + rootCount + ").");
            return;
        }

        boolean[] visited = new boolean[n];
        if (countReachable(root, children, visited) != n) {
            System.out.println("Invalid hierarchy: disconnected component or cycle detected.");
            return;
        }

        Result result = solve(n, root, children, rewards);

        System.out.println("\n--- DP State Table (Employee: Exclude | Include) ---");
        for (int i = 0; i < n; i++) {
            System.out.printf("Employee %d (reward=%d): Exclude = %d, Include = %d%n",
                    i, rewards[i], result.dp[i][0], result.dp[i][1]);
        }

        System.out.println("\n--- Output ---");
        System.out.println("Root (Top Manager): " + root);
        System.out.println("Maximum Reward: " + result.maxReward);
        System.out.println("Valid Selection (Employee IDs): " + result.selectedEmployees);
    }
}
