# Automated Test Coverage

Coverage describes executed instrumentation, not requirements completeness. JavaScript functions correspond to backend methods.

| Source | Metric | Covered | Total | Percent |
| --- | --- | ---: | ---: | ---: |
| Frontend | lines | 231 | 5333 | 4.33% |
| Frontend | statements | 261 | 6667 | 3.91% |
| Frontend | functions | 73 | 2154 | 3.38% |
| Frontend | branches | 190 | 5878 | 3.23% |
| Frontend | branchesTrue | 0 | 0 | 100% |

Backend package counters and frontend file counters are preserved in execution.json. HTML reports remain under backend/target/site/jacoco and frontend/coverage.

Establish a fresh successful instrumentation baseline before enforcing coverage floors. Prioritize branch coverage for business services; do not remove important services from the denominator.

## Backend Packages

| Package | Lines | Branches | Methods |
| --- | ---: | ---: | ---: |

## Proposed Regression Floors

Provisional floors round the measured percentage down to the nearest whole percentage point. Adopt only after resolving known failing workflows and confirming a repeatable baseline; raise branch targets for changed business packages as their missing scenarios are implemented.

| Source | Metric | Proposed minimum |
| --- | --- | ---: |
| Frontend | lines | 4% |
| Frontend | branches | 3% |
| Frontend | functions | 3% |
