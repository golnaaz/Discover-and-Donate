# Discover & Donate

A simplified campaign discovery and donation feature built for the ShareTheMeal Android assignment.

---

## Demo



https://github.com/user-attachments/assets/937664ff-e746-40cb-9df7-5ce6015b668f



| Discover | Donation | Success |
|---|---|---|
| ![Discover](docs/screenshots/discover_screen.png) | ![Donation](docs/screenshots/donate_screen.png) | ![Success](docs/screenshots/success_screen.png) |

---

## Build and run

1. Open the project in Android Studio (Meerkat or newer recommended).
2. Select the `app` run configuration and target a device or emulator running API 24+.
3. Click **Run**.

No backend or API keys are required. All data is simulated locally via `FakeApiConfig`.

---

## Run unit tests

```bash
./gradlew test
```

To run tests for a specific module:

```bash
./gradlew :core:data:test
./gradlew :core:domain:test
./gradlew :feature:discover:test
./gradlew :feature:donation:test
```

### Screenshot tests

Generate golden images (first run):
```bash
./gradlew updateDebugScreenshotTest
```

Validate against goldens:
```bash
./gradlew validateDebugScreenshotTest
```

---

## Run Maestro flows

Install Maestro:
```bash
curl -Ls "https://get.maestro.mobile.dev" | bash
export PATH="$PATH:$HOME/.maestro/bin"
```

Install and launch the app on a connected device or emulator, then run:

```bash
maestro test e2e/complete_donation.yaml
maestro test e2e/back_navigation.yaml
# or all at once:
maestro test e2e/
```

---

## Simulating different API responses

Edit `core/data/src/main/kotlin/.../fake/FakeApiConfig.kt` and change `mode`:

| Mode | Behaviour |
|---|---|
| `SUCCESS` | All requests succeed immediately after the configured delay |
| `ALWAYS_FAIL` | Every request throws a `FakeApiException` |
| `FLAKY` | Fails randomly at the configured `failureRate` (default 40%) |

```kotlin
object FakeApiConfig {
    val catalogDelay = 1_500L   // ms before catalog responds
    val donationDelay = 2_000L  // ms before donation responds
    val mode: FakeApiMode = FakeApiMode.FLAKY
    val failureRate = 0.4f      // used when mode = FLAKY
}
```

Rebuild and re-run after changing this file.

---

## Architecture

### Module structure

```
app/                    navigation wiring, MainActivity
core/
  data/                 repository implementations, fake API, DTOs, mappers
  domain/               models, repository interfaces, use cases
  designsystem/         design tokens (colours, typography, spacing), shared components
feature/
  discover/             campaign list screen
  donation/             donation screen and success screen
```

### Decisions

**Clean Architecture + MVI**
Domain models and repository interfaces live in `core/domain` with no Android dependencies. Data flows unidirectionally: repository → use case → ViewModel → UiState → UI.

**Single source of truth via `MutableStateFlow<Catalog?>`**
The repository holds the entire catalog in memory. After a successful donation, it updates `raisedAmount` in place so the Discover screen reflects the new total immediately when the user returns — no refetch needed.

**Idempotency at two layers**
The ViewModel generates a new key on every amount selection and holds it stable across retries. The repository additionally tracks processed keys to guard against duplicate emissions from the UI layer.

**`ImmutableList` for Compose stability**
Section lists and amount lists use `kotlinx.collections.immutable` to prevent unnecessary recompositions.

**Fake API as a swappable object**
`FakeApiConfig` and `FakeApiMode` are the only files that need changing to test different network scenarios. The rest of the app is unaware of whether the data source is real or simulated.

---

## Known limitations

- **`FakeApiConfig` requires a source edit and rebuild** to switch modes. A debug drawer or build-config flag would be more ergonomious but was out of scope.
- **`processedKeys` grows unbounded** in `CampaignRepositoryImpl`. Acceptable for an in-memory simulation; a production implementation would tie key lifetime to a database row or bounded LRU cache.
- **No offline support** — the assignment explicitly excluded it.
- **Amounts are hardcoded** (`€5`, `€10`, `€20`) in the ViewModel. The structure supports moving them to the API response without changing any UI code.
- **Image resolution** uses a local string-to-drawable map. A real implementation would use Coil or Glide with a URL.
- **No network sync on return to Discover.** The campaign progress updates immediately via a local `catalogState` mutation after a successful donation. In a real app, returning to the list would also trigger a background refresh to pick up other users' donations — and the fake data source would need to be stateful so `fetchCatalog()` reflects the donated amounts rather than always returning the original seed data.

---

## AI tool usage

This project was developed with [Claude Code](https://claude.com/claude-code) (Anthropic's CLI coding agent).

**Approach**

Claude Code (Anthropic's CLI coding agent) was used to speed up implementation — primarily for boilerplate, test writing, and Maestro flow syntax.
