<p align="center">
  <img src="src/main/resources/icon.png" width="180" alt="Lush Grass logo">
</p>

# Lush Grass

Lush Grass is a lightweight client-side visual mod that makes grass blocks and grassy landscapes look more natural and lush while preserving the vanilla style.

![Lush Grass before and after comparison](docs/images/before-after_1.png)

## Features

- Improves the appearance of vanilla grass blocks, making grasslands look lusher.
- Renders grass tufts on unobstructed grass blocks to add depth to grasslands.
- Provides client-side configuration with independent controls for grass-block coverage and grass-tuft rendering.
- Supports popular rendering optimization and shader mods, giving grass tufts the correct shader materials and vegetation movement.

## Requirements

- Minecraft 26.2
- NeoForge 26.2.0.25-beta or newer

## Configuration

The client configuration is stored in `config/lush_grass-client.toml`.

| Option | Default | Description |
| --- | --- | --- |
| `visuals.full_grass_block_coverage` | `true` | Improves vanilla grass blocks with continuous grass coverage. |
| `visuals.render_grass_tufts` | `true` | Renders short grass on unobstructed vanilla grass blocks. |

Changing either option refreshes the affected chunks.

## License

- Lush Grass is licensed under the [MIT License](LICENSE).
- Third-party notices: [NOTICE](NOTICE)
