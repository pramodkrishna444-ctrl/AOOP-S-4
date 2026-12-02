# Case Study 1: Smart Parking Management System – Design by Contract

Full Q1–Q5 answers are in [`../M3_Case_Studies_Complete_Solutions.md`](../M3_Case_Studies_Complete_Solutions.md#case-study-1-smart-parking-management-system--design-by-contract).

## Files
- [`SpotAllocator.java`](./src/smartparking/SpotAllocator.java) — DbC Javadoc contract (preconditions, postconditions, invariants, 6 non-signature clauses)
- [`AbstractSpotAllocator.java`](./src/smartparking/AbstractSpotAllocator.java) — Shared contract enforcement, synchronization, defensive copying, failure atomicity
- [`NearestFirstSpotAllocator.java`](./src/smartparking/NearestFirstSpotAllocator.java) — Implementation 1 (lowest floor & spot ID)
- [`ZonePrioritySpotAllocator.java`](./src/smartparking/ZonePrioritySpotAllocator.java) — Implementation 2 (exact zone priority over fallback)
- [`LoadBalancedFloorAllocator.java`](./src/smartparking/LoadBalancedFloorAllocator.java) — Implementation 3 (least-occupied floor balancing)
- [`SaboteurSpotAllocator.java`](./src/smartparking/SaboteurSpotAllocator.java) — Intentionally defective saboteur implementation
- [`SpotAllocatorContractTest.java`](./src/smartparking/SpotAllocatorContractTest.java) — Common contract-testing suite

## Run
```powershell
javac -d out src/smartparking/*.java
java -cp out smartparking.SpotAllocatorContractTest
```
