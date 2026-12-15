# `yuai-target-compose`

Android Jetpack Compose (Material 3) target driver and port manifest for [Yuai](https://github.com/yuai-design/yuai).

Built on top of [`yuai-source-jvm`](https://github.com/yuai-design/yuai-source-jvm) — bind your Kotlin/Java queries, streams, and commands once in `YuaiHost`, and render Yuai views natively with `YuaiRootView` on Android phones and tablets.

## Checking `.yuai` views against Android Compose

Pass `android.port.json` via `--port-manifest` or reference it in `yuai.toml`:

```toml
targets = ["android"]
ports = ["../yuai-target-compose/android.port.json"]
```

```bash
yuai check ./src/Main.yuai --port-manifest ../yuai-target-compose/android.port.json --targets android
```

## Usage

See [Examples/MainActivity.kt](./Examples/MainActivity.kt) for a full Android Activity wiring `YuaiHost`, automatic light/dark & orientation `setTarget(...)` syncing, and `YuaiRootView`.
