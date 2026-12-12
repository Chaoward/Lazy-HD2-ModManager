# Console Mod Manager

Mod zip file structure.
```text
example-mod.zip
├── 123456.patch_0
└── sub-directory/
    └── 54231.patch_0
```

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

The menu uses `WASD` input, `space` to toggle, `e` to open a selected item, `b` to return, and `q` to exit.
