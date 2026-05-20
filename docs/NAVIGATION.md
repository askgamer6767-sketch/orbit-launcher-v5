# Screens and Navigation Flow

```mermaid
flowchart TD
    Home["Home Grid + Adaptive Dock"] --> Search["Orbit Command Palette"]
    Home --> Settings["Launcher Settings"]
    Search --> Apps["Launch App"]
    Search --> Themes["Theme Studio"]
    Search --> Gestures["Gesture Studio"]
    Search --> Productivity["Focus Constellations"]
    Search --> Privacy["Privacy Dashboard"]
    Settings --> Widgets["Widget Surfaces"]
    Settings --> Backup["Backup and Restore"]
    Settings --> Plugins["Plugin Console"]
```

## Primary Screens

- Home: app grid, search entry, local predictions, adaptive dock, widget entry point.
- Search: fuzzy app search, command parsing, settings results.
- Productivity: focus profiles and local insights.
- Themes: color, shape, motion, icon scale, glass controls.
- Settings: refresh app index and jump to advanced surfaces.

## Secondary Screens

- Gestures: toggle safe gesture mappings.
- Widgets: AppWidgetHost-ready placement concepts.
- Backup: local JSON export/restore.
- Privacy: opt-in permission states.
- Plugins: declarative extension manifest surface.
