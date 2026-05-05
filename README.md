# Vacedo

Vacedo is a small Java application for logging personal “usage” events (trigger label and 0–10 intensity), viewing history, seeing events sorted by intensity, and viewing simple summary statistics. It uses a **custom singly linked list** for the chronological log, a **binary search tree** keyed by trigger name for frequencies, and a custom **insertion sort** for intensity ordering.

## Requirements

- **JDK 21** (matches the Eclipse project / `JavaSE-21` classpath).
- **Eclipse** with JUnit 5 (Jupiter) for running tests, or any environment that can compile this as a normal classpath project (not JPMS).

## How to run (instructor / grader)

1. Import **Existing Projects into Workspace** and select the `Vacedo` folder.
2. Run **`com.vacedo.app.VacedoGuiApp`** (main method). This is the **Swing GUI** required for the course rubric.
3. Optional: run **`com.vacedo.app.VacedoConsoleApp`** for the text-only menu.
4. Data is saved as **`vacedo_log.csv`** in the process **working directory** (often the project root when launched from Eclipse).

### If Eclipse says `ClassNotFoundException` for the main class

1. **Build the project:** ensure **Project → Build Automatically** is on, then **Project → Clean…** → clean `Vacedo` and build. After a successful build, you should see `bin/com/vacedo/app/…` populated with `.class` files.
2. **Fix red X errors:** open **Window → Show View → Problems**. Unresolved **JUnit** library is a common reason nothing compiles. Right-click the project → **Build Path → Configure Build Path → Libraries** → remove the broken JUnit entry if needed → **Add Library… → JUnit → JUnit 5**.
3. **Recreate the run configuration:** this project is **not** a Java module (no `module-info.java`). If you had an old launch config from a modular setup, open **Run → Run Configurations… →** your app → on the **Main** tab, clear any **Module** name and make sure the run uses the **classpath** (default for a normal project), or delete the configuration and use **right-click `VacedoConsoleApp.java` → Run As → Java Application** so Eclipse creates a fresh one.

## Tests

Run all classes under `com.vacedo.tests` as JUnit 5 tests (right-click package → Run As → JUnit Test).

## GitHub

**Repository URL:** `https://github.com/dingshijian/Vacedo`

## Rubric mapping (quick reference)

| Rubric item | Where it is satisfied |
|-------------|------------------------|
| GUI | `VacedoGuiApp` — full Swing UI with validated intensity (0–10). |
| Data structure 1 | `UsageLogList` — singly linked list with add, get, toList, clear, size. |
| Data structure 2 | `TriggerBST` — BST for trigger frequencies and most-common lookup. |
| Sorting | `UsageEventInsertionSort.sortByIntensity` — insertion sort with `UsageEvent` comparator. |
| Input validation | Console `readInt` bounds; GUI `JSpinner` 0–10; `UsageEvent` / CSV clamp intensity. |
| Unit tests | Package `com.vacedo.tests` — BST, list, sort, CSV, model, UI actions. |

Written documents (proposal, time log, lessons learned, user manual in slides, conclusion with **MERUSE**, presentation links) belong in your LMS submission, not in this repository.
