# Employee-Reward-Selection-DSA

Case Study No. 77 (**CO2 | Tree DP**) — Maximize total employee rewards in a company hierarchy without selecting both a manager and their direct report.

## Project Files
- [`EmployeeRewardSelection.java`](EmployeeRewardSelection.java) — Console-based Java implementation using bottom-up Tree DP (`computeDP`) and top-down selection recovery (`recoverSelection`).
- [`index.html`](index.html) — Interactive Tree DP visualizer and hierarchy builder UI.
- [`CaseStudy77_Report.md`](CaseStudy77_Report.md) — Algorithm design, pseudocode, test report, manual dry run, and complexity analysis.
- [`CaseStudy77_Employee_Reward_Selection.pdf`](CaseStudy77_Employee_Reward_Selection.pdf) — Formatted PDF documentation.

## Quick Run (Java)
```zsh
javac EmployeeRewardSelection.java
printf "7\n10 5 8 12 7 6 9\n0 1\n0 2\n1 3\n1 4\n2 5\n2 6\n" | java EmployeeRewardSelection
```

## Quick Run (Web UI)
Open `index.html` in your browser, or run:
```zsh
python3 -m http.server 8765
```
