# Console Mod Manager

A Maven/Java 17 console application that discovers ZIP-based mods, lets users enable or disable mods and nested options, and installs enabled `.patch_` files.

## Mod format

Each file in the mods directory must be a ZIP archive. Files whose names contain `.patch_` are installable. A file directly in the ZIP is a regular mod file; a file below a subdirectory is treated as an option. For example:

```text
example-mod.zip
├── textures.patch_base
└── high-resolution/
    └── textures.patch_hd
```

The top-level mod and each option have independent saved enablement states. Disabling a top-level mod skips all of its files.

## Run

```bash
mvn clean package
java -jar target/mod-manager-1.0.0.jar [path/to/config.json]
```

The default config path is `config.json`. A sample is included:

```json
{
  "modsDirectory": "mods",
  "installDirectory": "install",
  "saveFile": "mod-state.csv"
}
```

The menu uses arrow keys, Space to toggle, Enter to open a selected item, `b` to return, and `q` to exit. The application also accepts `w`/`s` as up/down fallbacks in terminals that do not expose arrow-key escape sequences.

## Design overview

- `Mod`, `ModCollection`, and `ConcreteMod` implement the Composite pattern.
- `Modloader` accepts a `ModReader` and builds one `ModCollection` per ZIP.
- `SaveHandler` persists `modPath,enable` CSV rows, including `::`-qualified option IDs.
- `Config` is a JSON-backed singleton.
- `ModInstaller` is a facade over discovery, state filtering, and file copying.
- `ModMenu` and its state classes implement the State pattern.
