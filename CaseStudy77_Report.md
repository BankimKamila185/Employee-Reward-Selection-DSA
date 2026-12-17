# Case Study No. 77: Employee Reward Selection

**Course:** Data Structures and Algorithm - III (B.Tech CSE 2024–28, Semester V)  
**Topic:** CO2 | Tree Dynamic Programming (Tree DP)  

---

## 1. Problem Statement

A company wants to maximize rewards for selected employees without selecting both a manager and their direct report. Develop a Java program using Tree DP to solve the modeled problem and justify the choice of algorithm.

### Objectives
- **Input:** Accept the employee hierarchy (rooted tree) and nonnegative reward values.
- **Compute Include & Exclude States:** For each employee node, compute the optimal subtree reward when the employee is included vs. excluded.
- **Combine Child States:** Aggregate results from all direct reports (children) bottom-up.
- **Recover Selected Employees:** Reconstruct the valid subset of employees that achieves the maximum reward.

---

## 2. Algorithm Design

### 2.1 Graph & State Representation
The company hierarchy is modeled as a **rooted tree** $T = (V, E)$, where:
- Each vertex $u \in V$ represents an employee with a nonnegative reward $w(u) \ge 0$.
- Each directed edge $(u, v) \in E$ represents a direct manager–report relationship ($u$ is the manager of $v$).

Finding the maximum total reward without selecting both a manager and a direct report is equivalent to the **Maximum Weight Independent Set (MWIS) on a Tree**.

For every node $u$, we define two DP states:
- `dp[u][0]` (**Exclude $u$**): Maximum reward obtainable from the subtree rooted at $u$ when employee $u$ is **not selected**.
- `dp[u][1]` (**Include $u$**): Maximum reward obtainable from the subtree rooted at $u$ when employee $u$ **is selected**.

### 2.2 State Transition Equations
For each node $u$ with children (direct reports) $C(u)$:

$$\text{dp}[u][0] = \sum_{v \in C(u)} \max\big(\text{dp}[v][0],\ \text{dp}[v][1]\big)$$

$$\text{dp}[u][1] = w(u) + \sum_{v \in C(u)} \text{dp}[v][0]$$

- **Base case (leaf node $u$ where $C(u) = \emptyset$):** $\text{dp}[u][0] = 0$ and $\text{dp}[u][1] = w(u)$.
- **Final answer at root $r$:** $\max(\text{dp}[r][0], \text{dp}[r][1])$.

### 2.3 Diagram / State Representation

```mermaid
flowchart TD
    E0["Employee 0 (Root)<br/>reward = 10<br/>dp[0][0]=34 | dp[0][1]=44"]
    E1["Employee 1<br/>reward = 5<br/>dp[1][0]=19 | dp[1][1]=5"]
    E2["Employee 2<br/>reward = 8<br/>dp[2][0]=15 | dp[2][1]=8"]
    E3["Employee 3<br/>reward = 12<br/>dp[3][0]=0 | dp[3][1]=12"]
    E4["Employee 4<br/>reward = 7<br/>dp[4][0]=0 | dp[4][1]=7"]
    E5["Employee 5<br/>reward = 6<br/>dp[5][0]=0 | dp[5][1]=6"]
    E6["Employee 6<br/>reward = 9<br/>dp[6][0]=0 | dp[6][1]=9"]

    E0 --> E1
    E0 --> E2
    E1 --> E3
    E1 --> E4
    E2 --> E5
    E2 --> E6

    style E0 fill:#d4edda,stroke:#28a745,stroke-width:2px
    style E3 fill:#d4edda,stroke:#28a745,stroke-width:2px
    style E4 fill:#d4edda,stroke:#28a745,stroke-width:2px
    style E5 fill:#d4edda,stroke:#28a745,stroke-width:2px
    style E6 fill:#d4edda,stroke:#28a745,stroke-width:2px
```
*(Green nodes represent the optimal valid selection `[0, 3, 4, 5, 6]` with maximum reward `44`.)*

### 2.4 Pseudocode

```text
ALGORITHM ComputeDP(u, children, rewards, dp)
    dp[u][0] <- 0
    dp[u][1] <- rewards[u]

    FOR each v in children[u] DO
        ComputeDP(v, children, rewards, dp)
        dp[u][0] <- dp[u][0] + max(dp[v][0], dp[v][1])
        dp[u][1] <- dp[u][1] + dp[v][0]
    END FOR
END ALGORITHM

ALGORITHM RecoverSelection(u, canInclude, children, dp, selected)
    IF canInclude AND dp[u][1] > dp[u][0] THEN
        Add u to selected
        FOR each v in children[u] DO
            RecoverSelection(v, FALSE, children, dp, selected)
        END FOR
    ELSE
        FOR each v in children[u] DO
            RecoverSelection(v, TRUE, children, dp, selected)
        END FOR
    END IF
END ALGORITHM

ALGORITHM SolveEmployeeRewardSelection(N, root, children, rewards)
    IF N == 0 THEN
        RETURN (0, [])
    END IF
    Initialize dp[0..N-1][0..1]
    ComputeDP(root, children, rewards, dp)
    maxReward <- max(dp[root][0], dp[root][1])
    selected <- []
    RecoverSelection(root, TRUE, children, dp, selected)
    RETURN (maxReward, selected)
END ALGORITHM
```

---

## 3. Java Source Code

The complete, runnable console-based Java implementation is provided in [EmployeeRewardSelection.java](file:///Users/bankimkamila/DSA%20V%20/EmployeeRewardSelection.java).

Key implementation highlights:
- Uses `long` for reward sums to prevent 32-bit integer overflow on large hierarchies.
- Validates input (nonnegative rewards, unique manager per report, single root, no cycles or disconnected components).
- Separates DP computation (`computeDP`) from employee recovery (`recoverSelection`).

---

## 4. Test Report

### 4.1 Verified Input / Output Examples

#### Test Case 1: Normal Balanced Hierarchy ($N = 7$)
- **Input:**
  ```text
  7
  10 5 8 12 7 6 9
  0 1
  0 2
  1 3
  1 4
  2 5
  2 6
  ```
- **Observed Output:**
  ```text
  Maximum Reward: 44
  Valid Selection (Employee IDs): [0, 3, 4, 5, 6]
  ```

#### Test Case 2: Skewed / Chain Hierarchy ($N = 4$)
*(Demonstrates why level-by-level greedy or picking the highest single reward can fail: picking node `1` (20) and `3` (10) yields `30`, whereas picking `0` (10) and `2` (15) yields `25`.)*
- **Input:**
  ```text
  4
  10 20 15 10
  0 1
  1 2
  2 3
  ```
- **Observed Output:**
  ```text
  Maximum Reward: 30
  Valid Selection (Employee IDs): [1, 3]
  ```

#### Test Case 3: Boundary Case — Single Employee ($N = 1$)
- **Input:**
  ```text
  1
  50
  ```
- **Observed Output:**
  ```text
  Maximum Reward: 50
  Valid Selection (Employee IDs): [0]
  ```

#### Test Case 4: Boundary Case — Zero Rewards ($N = 3$)
- **Input:**
  ```text
  3
  0 0 0
  0 1
  0 2
  ```
- **Observed Output:**
  ```text
  Maximum Reward: 0
  Valid Selection (Employee IDs): []
  ```

---

### 4.2 Manual Dry Run (Test Case 1: $N = 7$)

**Tree Structure & Rewards:**  
`0` (10) $\to$ `{1, 2}`; `1` (5) $\to$ `{3, 4}`; `2` (8) $\to$ `{5, 6}`; leaves: `3` (12), `4` (7), `5` (6), `6` (9).

#### Step 1: Bottom-Up DP Computation (`computeDP`)
1. **Leaf `3` (reward 12):** `dp[3][0] = 0`, `dp[3][1] = 12`
2. **Leaf `4` (reward 7):** `dp[4][0] = 0`, `dp[4][1] = 7`
3. **Node `1` (reward 5, children `3, 4`):**
   - `dp[1][0] = max(0, 12) + max(0, 7) = 12 + 7 = 19`
   - `dp[1][1] = 5 + dp[3][0] + dp[4][0] = 5 + 0 + 0 = 5`
4. **Leaf `5` (reward 6):** `dp[5][0] = 0`, `dp[5][1] = 6`
5. **Leaf `6` (reward 9):** `dp[6][0] = 0`, `dp[6][1] = 9`
6. **Node `2` (reward 8, children `5, 6`):**
   - `dp[2][0] = max(0, 6) + max(0, 9) = 6 + 9 = 15`
   - `dp[2][1] = 8 + dp[5][0] + dp[6][0] = 8 + 0 + 0 = 8`
7. **Root `0` (reward 10, children `1, 2`):**
   - `dp[0][0] = max(19, 5) + max(15, 8) = 19 + 15 = 34`
   - `dp[0][1] = 10 + dp[1][0] + dp[2][0] = 10 + 19 + 15 = 44`

**Maximum Reward:** $\max(\text{dp}[0][0], \text{dp}[0][1]) = \max(34, 44) = 44$.

#### Step 2: Top-Down Selection Recovery (`recoverSelection`)
1. At `0` (`canInclude = true`): `dp[0][1] (44) > dp[0][0] (34)` $\implies$ **Select `0`**. Recurse on `1` and `2` with `canInclude = false`.
2. At `1` (`canInclude = false`): **Exclude `1`**. Recurse on `3` and `4` with `canInclude = true`.
3. At `3` (`canInclude = true`): `dp[3][1] (12) > dp[3][0] (0)` $\implies$ **Select `3`**.
4. At `4` (`canInclude = true`): `dp[4][1] (7) > dp[4][0] (0)` $\implies$ **Select `4`**.
5. At `2` (`canInclude = false`): **Exclude `2`**. Recurse on `5` and `6` with `canInclude = true`.
6. At `5` (`canInclude = true`): `dp[5][1] (6) > dp[5][0] (0)` $\implies$ **Select `5`**.
7. At `6` (`canInclude = true`): `dp[6][1] (9) > dp[6][0] (0)` $\implies$ **Select `6`**.

**Recovered Valid Selection:** `[0, 3, 4, 5, 6]` (Total = $10 + 12 + 7 + 6 + 9 = 44$, no manager–report pair selected).

---

## 5. Analysis

### 5.1 Algorithm Justification
1. **Optimal Substructure:** In a rooted tree, whether an employee $u$ can be selected depends *only* on whether $u$'s parent is selected. Once $u$'s decision (include/exclude) is fixed, each child's subtree becomes an independent subproblem.
2. **Why Greedy Fails:**
   - Selecting employees in decreasing order of reward fails when a high-reward manager blocks multiple moderate-reward direct reports whose combined reward is higher (e.g., manager = `20`, two reports = `15` and `15`).
   - Alternate-level coloring (even levels vs. odd levels) also fails on chains or uneven trees (e.g., Test Case 2, or a chain `10 - 1 - 1 - 10` where selecting the two endpoints `10 + 10 = 20` skips two consecutive middle nodes).
3. **Why Tree DP is Ideal:** By maintaining just two states (`include` and `exclude`) per node, Tree DP evaluates all valid combinations implicitly in linear time.

### 5.2 Complexity Analysis & Comparison

| Approach | Time Complexity | Space Complexity | Notes |
| :--- | :--- | :--- | :--- |
| **Tree DP (Implemented)** | $O(N)$ | $O(N)$ | Visits each node and edge a constant number of times (2 DFS passes). |
| **Straightforward Brute Force** | $O(2^N \cdot N)$ | $O(N)$ | Enumerates all $2^N$ subsets and checks $N-1$ edges for validity; infeasible for $N > 25$. |

- **Time Complexity of Tree DP:** Each of the $N$ employees is processed once in `computeDP` and once in `recoverSelection`, summing over its direct reports. Since $\sum_{u=0}^{N-1} |C(u)| = N - 1$, total time is **$O(N)$** (plus $O(K \log K)$ for sorting the $K \le N$ selected IDs for clean output, or $O(N)$ if printed in DFS order).
- **Space Complexity of Tree DP:** Storing the adjacency list takes $O(N)$ space, the `dp[N][2]` table takes $O(N)$ space, and the recursion call stack takes $O(H)$ space where $H \le N$ is the height of the hierarchy. Total space is **$O(N)$**.

### 5.3 Assumptions
- The company hierarchy forms a **valid rooted tree** (a single top-level root/CEO, every other employee has exactly one direct manager, and there are no cycles).
- All employee reward values are **nonnegative** (`>= 0`).
- Total reward fits within a 64-bit signed integer (`long`).
- In case of ties between including and excluding a node (`dp[u][1] == dp[u][0]`), the implementation prefers excluding `u` (`dp[u][1] > dp[u][0]`), which still yields the exact maximum reward and a valid selection.
