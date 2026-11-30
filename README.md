# TerraNeoSlop - A Terra fork for NeoForge

This is a shoddy AI slop generated fork of Terra to get it working in NeoForge, hence the name. However, it has been reworked recently with Gemini 4 Neon and is greatly improved.

All builds bundle the **Origen** (`v2.2.1`) world generation config pack out of the box (see [THIRD_PARTY_NOTICES](THIRD_PARTY_NOTICES) for attribution).

## Supported Versions

| Branch | Terra | Minecraft | NeoForge | Java | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `Terra-6.5.0-NeoForge-1.21.1` | 6.5.0 | 1.21.1 | `21.1.219` | JDK 21 | Supported |
| `Terra-7.0.0-NeoForge-1.21.1` | 7.0.0 | 1.21.1 | `21.1.219` | JDK 21 | Supported |
| `Terra-7.0.0-NeoForge-1.21.11` | 7.0.0 | 1.21.11 | `21.11.38-beta` | JDK 21 | Supported |
| `Terra-7.0.0-NeoForge-26.2` | 7.0.0 | 26.2 | `26.2.0.95` | JDK 25 | Supported |
| `Terra-7.0.0-NeoForge-26.3` | 7.0.0 | 26.3 | `26.3.0.118` | JDK 25 | Supported |

> **Single-player / CurseForge note (1.21.11):** CurseForge's bundled `java-runtime-delta` omits the `jdk.random` module required by Terra's math library (`Seismic`). Point your 1.21.11 profile to a full OpenJDK / Temurin 21 installation instead.

## Building

Each branch includes a build script that checks your Java version and compiles the NeoForge release JAR:

```bash
./scripts/build-neoforge.sh
```

Useful flags:
- `./scripts/build-neoforge.sh --clean` — run a clean build
- `./scripts/build-neoforge.sh --with-fabric` — also build the Fabric JAR to verify multi-platform compatibility

Or invoke Gradle directly (Linux/macOS or Windows):

```bash
./gradlew :platforms:neoforge:build       # Linux / macOS
gradlew.bat :platforms:neoforge:build     # Windows
```

The built mod JAR is placed in `platforms/neoforge/build/libs/Terra-neoforge-*.jar` (use the release JAR without `-dev`, `-shaded`, or `-sources` suffixes).

## Running a NeoForge Test Server

Every branch also includes a server launcher script at `scripts/start-neoforge-server.sh`. It automatically downloads and installs the matching NeoForge server version, copies your freshly built Terra NeoForge JAR into `mods/`, configures `server.properties` with `level-type=terra:origen/origen`, and starts the server:

```bash
./scripts/start-neoforge-server.sh --dir ./test-server --memory 4G --accept-eula
```

Run `./scripts/start-neoforge-server.sh --help` to see all options (custom world preset, JAR path, NeoForge version, memory, etc.).

## Credits & Thanks

- Huge thanks to the creators and maintainers of [Terra](https://github.com/PolyhedralDev/Terra) (PolyhedralDev) for building an incredible world generation engine.
- Special thanks to [Rearth](https://github.com/Rearth/Origen) for creating Origen and making my Minecraft experience so much better!

## Third-Party Notices

This project bundles a repackaged copy of **Origen** by Rearth under the Creative Commons Attribution 4.0 International (CC-BY-4.0) license. See [THIRD_PARTY_NOTICES](THIRD_PARTY_NOTICES) for full details.

## Licensing

Parts of Terra are licensed under either the MIT License or the GNU General Public License, version 3.0.

* Our API is licensed under the [MIT License](LICENSE), to ensure that everyone is able to freely use it however they want.
* Our core addons are also licensed under the [MIT License](LICENSE), to ensure that people can freely use code from them to learn and make their own addons, without worrying about GPL infection.
* Our platform-agnostic implementations and platform implementations are licensed under the [GNU General Public License, version 3.0](common/implementation/LICENSE), to ensure that they remain free software wherever they are used.

If you're not sure which license a particular file is under, check:

* The file's header
* The `LICENSE` file in the closest parent folder of the file in question
