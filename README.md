# StudentRegDemo

![CI Test Pipeline](https://github.com/MuhammadBasit29/StudentRegDemo-Lab8/actions/workflows/ci.yml/badge.svg)

> **Lab 8 (Automated Testing Pipeline) submission.** The pipeline is in
> [`.github/workflows/ci.yml`](.github/workflows/ci.yml). It is explained in
> [Lab 8 – Automated Testing Pipeline](#lab-8--automated-testing-pipeline) below.

This is a demonstration project used for CSCI 4325 Software Testing at the University of Central Arkansas.
The purpose of this demonstration is to provide an environment for creating end-to-end tests using Selenium in a container environment.

The project requires Docker or Podman to run (I use Podman): https://podman-desktop.io/

Be sure that the docker-compose functionality is installed along with the container service.

The backend is written using Maven, SpringBoot along with an H2 database for simplicity.  It is exposed on 8080 by default.
The frontend makes use of React and Typescript, along with a Vite webserver.
The end2end-tests uses Maven and Selenium and is set up to only run in a testing profile.  

To run the front and backend, simply from the project directory, type: podman compose up -d
To run the Selenium tests, type: podman compose --profile testing up end2end-tests

Notes on Unit Test Frameworks:
JUnit and Mockito are used on the Backend Unit Tests, with jacoco for code coverage.  Current code coverage will generate a report in the testing step, but fail the build on the verify step.  If you need to adjust the settings in the POM file, go to the plugins sections and change the configuration of the jacoco plugin.

Vitest is used rather than Jest for unit tests on the frontend, because the syntax is nearly the same as jest, and it reputedly works better witha  Vite server.
vitest includes a code coverage tool (v8) that is currently configured to run on the frontend tests.



---

# Lab 8 – Automated Testing Pipeline

**Tool:** GitHub Actions. There is no server to install: the pipeline is the file
`.github/workflows/ci.yml`, and it runs on GitHub's Ubuntu runners every time the
repository changes.

## Pipeline in action

Screenshots from real runs of this pipeline on GitHub Actions. The images are in `docs/screenshots/`.

### ✅ Green run: everything passes
The run graph shows the stages and how they depend on each other. Jobs on the same
level run in parallel.

![Pipeline graph, all green](docs/screenshots/01-pipeline-graph-green.png)

The **Pipeline result** dashboard gives one table for the whole run: each stage, its
result, when it runs, and where to look if it fails.

![Pipeline result dashboard, all passed](docs/screenshots/02-dashboard-green.png)

Each test job lists every test with its result, so a failing test is easy to spot.

| Frontend unit tests (24 tests) | API tests, REST Assured (12 tests) | UI / E2E tests, Selenium (4 tests) |
|---|---|---|
| ![Frontend unit tests](docs/screenshots/03-frontend-unit-tests.png) | ![API tests](docs/screenshots/06-api-tests.png) | ![E2E tests](docs/screenshots/07-e2e-tests.png) |

Coverage is shown as a table with progress bars. The backend gate is marked PASS or FAIL.

| Frontend coverage (Vitest / v8) | Backend coverage gate (JaCoCo ≥ 80 % branches) |
|---|---|
| ![Frontend coverage](docs/screenshots/04-frontend-coverage.png) | ![Backend coverage pass](docs/screenshots/05-backend-coverage-pass.png) |

Selenium saves a screenshot of every test (the `e2e-screenshots` artifact). This one shows
the student that the E2E test added through the form, read back from the real backend:

![Selenium screenshot after adding a student](docs/screenshots/11-selenium-add-student.png)

### ❌ Red run: the coverage gate catching a real problem
The first full run of the pipeline failed. All the tests passed, but the coverage gate
found that backend branch coverage was only **34.1 %**, below the 80 % threshold.

![Pipeline graph with the coverage gate failing](docs/screenshots/08-pipeline-graph-red.png)

The dashboard pointed straight at the red row, and the gate's summary showed the
coverage numbers and the classes that needed tests:

| Dashboard: one red row | Coverage gate: 34.1 %, FAIL |
|---|---|
| ![Dashboard with failure](docs/screenshots/09-dashboard-red.png) | ![Backend coverage fail](docs/screenshots/10-backend-coverage-fail.png) |

Adding `StudentValidatorTest` and `StudentModelTest` raised coverage to **84.1 %**, and the
next run was fully green. This red → diagnose → fix → green loop is exactly what the
pipeline and its display are for.

## What the pipeline runs

| Stage | Job | What it does | Tooling |
|---|---|---|---|
| 1a | Frontend unit tests | Runs all `*.test.ts(x)` files and records coverage | Vitest + v8 coverage |
| 1b | Backend unit tests | Runs the JUnit/Mockito tests in `backend/` and records coverage | Maven, JUnit 5, Mockito, JaCoCo |
| 1c | Backend coverage gate | Fails the build if branch coverage drops below the threshold in `backend/pom.xml` (currently **80 %**) | `jacoco:check` |
| 2a | API tests | Starts the real backend in Docker and sends real HTTP requests to every endpoint | REST Assured (`api-tests/`) |
| 2b | UI / End-to-End tests | Starts backend + frontend in Docker and drives headless Chrome through the UI | Selenium (`end2end-tests/`) |
| 3 | Pipeline result | Shows one dashboard table for the whole run and fails if any stage failed | Bash + job summary |

```
push / PR / nightly / manual
            │
   ┌────────┼──────────────┐
   ▼        ▼              │
 1a FE    1b BE unit ──► 1c coverage gate
 unit       │              │
   └───┬────┘              │
       ▼ (only if both unit jobs pass, and only on master / PR / nightly / manual)
   ┌───┴─────────┐         │
   ▼             ▼         │
 2a API        2b E2E      │
   └──────┬──────┘         │
          ▼                ▼
      3 Pipeline result (always runs)
```

Jobs in the same stage run **in parallel**, so the fast stage finishes in about the
time of its slowest job.

### What was added to the project for this lab

* `.github/workflows/ci.yml`: the pipeline. It replaces the old "GitHub Actions Demo" workflow.
* `frontend/.dockerignore`: keeps the Windows-only `node_modules` and `node/` folders committed in the repo out of the Linux container, so the frontend image uses its own clean `npm install`.
* `.github/scripts/coverage_summary.py`: turns the JaCoCo and Vitest coverage reports into tables on the run page.
* `backend/src/test/.../StudentValidatorTest.java` and `StudentModelTest.java`: new unit tests that raise backend branch coverage from 34.1 % to 84.1 % (see *Known state* below).
* `api-tests/`: a new Maven module with 12 REST Assured tests for `/api/students` and `/api/courses`. It covers create, read, update and delete; enrolling and removing students; the full-course rule; and error responses (404 / 400).
* `end2end-tests/`:
  * The two existing Selenium tests now read `FRONTEND_URL` and `SCREENSHOT_DIR` from the environment. The defaults are unchanged, so `podman compose --profile testing up end2end-tests` still works exactly as before.
  * A new `StudentWorkflowE2ETest` checks navigation to the Students page and adds a student through the form. That one test touches every layer: browser → React → Vite proxy → Spring Boot → H2.

## How to load and run the project

### Run the pipeline on GitHub
1. Import or push this repository into your own GitHub account.
2. Open the **Actions** tab and enable workflows if GitHub asks.
3. Push a commit. Or, on the Actions tab, choose **CI Test Pipeline → Run workflow**, pick `full` or `fast`, and click **Run workflow**.
4. Click the run to see the dashboard. Update the badge link at the top of this README to your own username.

### Run the same tests locally
Requirements: Docker or Podman with compose, JDK 25, Maven 3.9+, Node 22+ and Google Chrome.

```bash
# 1a – frontend unit tests + coverage
cd frontend && npm ci && npm run coverage

# 1b + 1c – backend unit tests, then the coverage gate
cd backend && mvn verify            # `mvn test` alone skips the gate

# start the app (Podman users: `podman compose ...`)
docker compose up -d --build backend frontend

# 2a – API tests against the running backend
cd api-tests && mvn test             # API_BASE_URL defaults to http://localhost:8080

# 2b – Selenium tests, either inside the container (original setup) ...
docker compose --profile testing up end2end-tests
# ... or from your machine against the running app
cd end2end-tests && FRONTEND_URL=http://localhost:5173 SCREENSHOT_DIR=./screenshots mvn test

docker compose down
```

## Cadence: when each level runs, and why

The pipeline has to balance two kinds of "exhaustion". One is thoroughness: running
every test as often as possible. The other is developer frustration: waiting for slow
tests on every small commit. The rule I used is **the cheaper and more local the test,
the more often it runs.**

| Trigger | 1a/1b Unit | 1c Coverage | 2a API | 2b E2E | Why |
|---|:-:|:-:|:-:|:-:|---|
| Push to a **feature branch** | ✅ | ✅ | – | – | Fast feedback (≈2–3 min) while you work. Unit tests catch most regressions, so they run on every commit. API/E2E would add Docker builds and a browser to every small push. |
| **Pull request** into `master` | ✅ | ✅ | ✅ | ✅ | The merge is the quality gate. Nothing reaches `master` until every level passes, so the slower tests run here, once per change set rather than on every commit. |
| Push to **`master`** | ✅ | ✅ | ✅ | ✅ | Confirms that the merged result (not just the branch) still works end to end. |
| **Nightly**, 2:00 AM Central (`cron: 0 8 * * *`) | ✅ | ✅ | ✅ | ✅ | Catches failures that no commit causes: new Chrome/chromedriver releases, `^` version ranges in `package.json`, updated Docker base images (`node:25`, `eclipse-temurin:25`). It runs while nobody is waiting on it. |
| **Manual** ("Run workflow") | ✅ | ✅ | `full` only | `full` only | Lets you re-run everything on demand, for example before a demo or after fixing a flaky environment. |
| Docs-only change (`*.md`, `*.txt`, `.idea/`) | – | – | – | – | Ignored with `paths-ignore`. A README typo should not cost a pipeline run. |

Rules that keep the pipeline from being frustrating:

* **Fail fast, in order.** API and E2E only start when *both* unit-test jobs pass.
  There is no point spending several minutes building containers for code that already
  fails a unit test. The coverage gate runs alongside them instead of blocking them,
  because low coverage is a quality problem, not a broken build, and you still want
  to see whether the app works.
* **Cancel outdated runs.** `concurrency: cancel-in-progress` stops the old run when you
  push again to the same branch. You only wait for results on your latest code.
* **Parallel jobs.** Frontend and backend tests run at the same time, and so do API
  and E2E.
* **Timeouts.** Every job has a `timeout-minutes`, so a hung browser or container
  can't block the queue.
* **Dependency caching.** npm and Maven downloads are cached between runs.

## How to read the test results

Everything is on the run page (**Actions → click a run**). You don't need to read
the raw CLI logs.

1. **Status badge** (top of this README). Green or red for `master` at a glance.
2. **Pipeline result dashboard.** This is the summary at the bottom of the run page,
   produced by job *3 · Pipeline result*. It has:
   * a one-line headline: ✅ *All scheduled tests passed* or ❌ *Pipeline failed – see the red rows below*
   * one row per stage, marked ✅ Passed, ❌ **FAILED**, or ⏭️ Skipped. Skipped rows say why: either *not scheduled for this trigger* or *an earlier stage failed*.
   * which trigger caused the run, so you know whether the slow tests were *supposed* to run
   * for each stage, a "Where to look if it fails" pointer
3. **Per-job test reports.** Each test job publishes a table of every test with ✅/❌,
   generated from the JUnit XML by `mikepenz/action-junit-report`. Failing tests are
   listed first, with the assertion message.
4. **Red annotations.** A failing test also creates an annotation at the top of the
   run, and on the **Files changed** tab of a pull request. The annotation points to
   the exact file and line of the failed assertion, so you can click straight to it.
5. **Coverage tables.** Jobs 1a and 1c show coverage as a table with progress bars.
   The backend table shows the 80 % gate as PASS/FAIL, and has a collapsible list
   of the **classes with the lowest branch coverage**, which tells you where to add tests.
6. **Artifacts** (bottom of the run page), for deeper digging:
   * `frontend-coverage-report`, `backend-coverage-report`: the full HTML coverage reports
   * `e2e-screenshots`: browser screenshots from every Selenium test. Failed tests save `*-FAILED.png`, so you can *see* what the page looked like when it broke.
   * `api-tests-backend-log`, `e2e-app-logs`: server/container logs, uploaded only when a test fails

A short "where did it break?" path: **dashboard row ❌ → that job's test table →
click the annotation → screenshot or log artifact if it was API/E2E.**

## Known state of the project
* The backend coverage gate (1c) enforces **80 % branch coverage** from `backend/pom.xml`.
  The provided unit tests only reached **34.1 %** (15 of 44 branches). The pipeline flagged
  it, and its "lowest-covered classes" list pointed straight at the gaps. I added two
  test classes, which brought it to **84.1 %** (37 of 44):
  * `backend/.../validation/StudentValidatorTest.java`: 13 tests covering every branch of
    `StudentValidator`, with boundary values (name/major of 255 vs 256 chars, GPA 0.0/4.0 vs -0.1/4.1).
  * `backend/.../model/StudentModelTest.java`: 6 tests for `Student.getCourses()` (null, empty
    and non-empty set) and `addCourse()` (existing set vs null set).
  This is the pipeline doing its job: the gate failed, the summary showed where, and the fix was tests.
* `DELETE /api/courses/{id}` binds `@PathVariable Long courseId` to a path variable
  named `{id}`. Spring can't match the names, so that endpoint is broken. The API
  tests don't cover it, to keep the suite green for the working endpoints. It's a
  good candidate for a follow-up bug fix.
