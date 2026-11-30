# Automated Test Coverage

Coverage describes executed instrumentation, not requirements completeness. JavaScript functions correspond to backend methods.

| Source | Metric | Covered | Total | Percent |
| --- | --- | ---: | ---: | ---: |
| Backend | INSTRUCTION | 19557 | 22038 | 88.74% |
| Backend | BRANCH | 1047 | 1570 | 66.69% |
| Backend | LINE | 3776 | 4231 | 89.25% |
| Backend | COMPLEXITY | 1334 | 1836 | 72.66% |
| Backend | METHOD | 964 | 1033 | 93.32% |
| Backend | CLASS | 242 | 242 | 100.00% |
| Frontend | lines | 233 | 5341 | 4.36% |
| Frontend | statements | 264 | 6686 | 3.94% |
| Frontend | functions | 73 | 2171 | 3.36% |
| Frontend | branches | 193 | 5903 | 3.26% |
| Frontend | branchesTrue | 0 | 0 | 100% |

Backend package counters and frontend file counters are preserved in execution.json. HTML reports remain under backend/target/site/jacoco and frontend/coverage.

Establish a fresh successful instrumentation baseline before enforcing coverage floors. Prioritize branch coverage for business services; do not remove important services from the denominator.

## Backend Packages

| Package | Lines | Branches | Methods |
| --- | ---: | ---: | ---: |
| com/discuss/discuss/service/audit | 100.00% | 50.00% | 100.00% |
| com/discuss/discuss/service/admin | 98.02% | 89.36% | 100.00% |
| com/discuss/discuss/mapper/report | 91.30% | 62.50% | 83.33% |
| com/discuss/discuss/dto/community | 100.00% | 100.00% | 100.00% |
| com/discuss/discuss/service/auth | 94.51% | 70.16% | 87.10% |
| com/discuss/discuss/service/auth/email | 88.89% | 80.00% | 88.46% |
| com/discuss/discuss/controller/chat | 91.18% | N/A | 84.21% |
| com/discuss/discuss/dto/media | N/A | N/A | N/A |
| com/discuss/discuss/controller/user | 100.00% | N/A | 100.00% |
| com/discuss/discuss/dto/common | N/A | N/A | N/A |
| com/discuss/discuss/dto/comment | 100.00% | N/A | 100.00% |
| com/discuss/discuss/service/notification | 86.03% | 62.26% | 93.75% |
| com/discuss/discuss/service/community | 95.67% | 85.62% | 95.70% |
| com/discuss/discuss/service/post | 97.51% | 85.81% | 98.68% |
| com/discuss/discuss/controller/admin | 100.00% | 60.00% | 100.00% |
| com/discuss/discuss | 33.33% | N/A | 50.00% |
| com/discuss/discuss/exception/user | 88.46% | N/A | 87.50% |
| com/discuss/discuss/controller/community | 97.96% | 75.00% | 100.00% |
| com/discuss/discuss/config | 93.18% | 62.50% | 94.74% |
| com/discuss/discuss/exception/community | 93.18% | N/A | 87.50% |
| com/discuss/discuss/mapper/post | 93.18% | 70.00% | 100.00% |
| com/discuss/discuss/mapper/auth | 100.00% | N/A | 100.00% |
| com/discuss/discuss/exception/media | 87.10% | N/A | 75.00% |
| com/discuss/discuss/exception/post | 79.31% | N/A | 75.00% |
| com/discuss/discuss/service/report | 75.25% | 59.30% | 100.00% |
| com/discuss/discuss/exception/comment | 75.00% | N/A | 75.00% |
| com/discuss/discuss/service/media | 70.99% | 38.70% | 91.86% |
| com/discuss/discuss/enums | 100.00% | N/A | 100.00% |
| com/discuss/discuss/mapper/chat | 91.78% | 36.76% | 100.00% |
| com/discuss/discuss/dto/admin | 100.00% | N/A | 100.00% |
| com/discuss/discuss/exception/auth | 92.50% | N/A | 88.89% |
| com/discuss/discuss/repository | N/A | N/A | N/A |
| com/discuss/discuss/controller/notification | 100.00% | 100.00% | 100.00% |
| com/discuss/discuss/mapper/user | 93.22% | 80.77% | 100.00% |
| com/discuss/discuss/utils | 100.00% | N/A | 100.00% |
| com/discuss/discuss/dto/post | 100.00% | N/A | 100.00% |
| com/discuss/discuss/controller/auth | 100.00% | 75.00% | 100.00% |
| com/discuss/discuss/controller/post | 100.00% | 66.67% | 100.00% |
| com/discuss/discuss/config/init | 85.26% | 50.00% | 86.67% |
| com/discuss/discuss/controller/comment | 100.00% | 50.00% | 100.00% |
| com/discuss/discuss/dto/auth | 100.00% | N/A | 100.00% |
| com/discuss/discuss/dto/notification | 100.00% | N/A | 100.00% |
| com/discuss/discuss/config/logging | 100.00% | 83.33% | 100.00% |
| com/discuss/discuss/repository/chat | N/A | N/A | N/A |
| com/discuss/discuss/entity | 100.00% | 100.00% | 100.00% |
| com/discuss/discuss/service/user | 99.29% | 85.94% | 96.23% |
| com/discuss/discuss/exception/chat | 90.62% | N/A | 85.71% |
| com/discuss/discuss/exception/report | 76.92% | N/A | 75.00% |
| com/discuss/discuss/service/comment | 93.27% | 72.92% | 73.91% |
| com/discuss/discuss/utils/annotation/auth | 94.74% | 92.86% | 100.00% |
| com/discuss/discuss/dto/user | 100.00% | 100.00% | 100.00% |
| com/discuss/discuss/mapper/page | 100.00% | N/A | 100.00% |
| com/discuss/discuss/mapper/comment | 100.00% | 87.50% | 100.00% |
| com/discuss/discuss/service/chat | 92.68% | 74.83% | 93.18% |
| com/discuss/discuss/dto/report | 100.00% | 16.67% | 100.00% |
| com/discuss/discuss/dto/chat | 100.00% | N/A | 100.00% |
| com/discuss/discuss/mapper/community | 79.12% | 65.62% | 80.00% |
| com/discuss/discuss/controller/report | 83.33% | 33.33% | 100.00% |
| com/discuss/discuss/service/auth/social | 65.33% | 39.29% | 90.91% |
| com/discuss/discuss/exception | 64.52% | 50.00% | 66.67% |

## Proposed Regression Floors

Provisional floors round the measured percentage down to the nearest whole percentage point. Adopt only after resolving known failing workflows and confirming a repeatable baseline; raise branch targets for changed business packages as their missing scenarios are implemented.

| Source | Metric | Proposed minimum |
| --- | --- | ---: |
| Backend | LINE | 89% |
| Backend | BRANCH | 66% |
| Backend | METHOD | 93% |
| Frontend | lines | 4% |
| Frontend | branches | 3% |
| Frontend | functions | 3% |
