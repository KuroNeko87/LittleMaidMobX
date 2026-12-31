# Native pack format: proposal

**Not for the first release.** Historical packs stay supported through their own path.

Goal: a model, its looks, voices and animations without any program code, made in ordinary tools.

```
my-maids.zip
  lmmx-pack.json
  models/<id>.geo.json
  textures/<look>/<colour>.png
  textures/<look>/armor/<material>_<layer>.png
  animations/<id>.animation.json
  sounds/<voice>/...ogg
  previews/<id>.png
```

```json
{
  "format": 1,
  "id": "example_maids",
  "name": "Example Maids",
  "version": "1.0.0",
  "authors": ["Someone"],
  "license": "CC BY-NC 4.0",
  "requires": { "littlemaidmobx": ">=8.3" },
  "models": {
    "classic": {
      "geometry": "models/classic.geo.json",
      "animations": "animations/classic.animation.json",
      "size": { "width": 0.5, "height": 1.35, "eyes": 1.2 },
      "attach": { "main_hand": "RightArm", "off_hand": "LeftArm", "head": "Head" },
      "options": { "apron": { "bone": "Apron", "default": true } }
    }
  },
  "looks": {
    "sakura": { "model": "classic", "name": "Sakura", "colours": "textures/sakura", "wild": "textures/sakura/wild.png", "voice": "soft" }
  },
  "voices": { "soft": "sounds/soft" }
}
```

| Question | Proposal |
|---|---|
| Geometry | The Bedrock entity format. **Blockbench exports it directly**, so no special exporter is needed |
| Animation | Bedrock animation files, reading only fixed keyframes and a short list of variables. No scripts |
| Names | `pack:look`, stable for ever. Old texture names stay as they are |
| Colours | 16 by name, missing ones shown as missing |
| Newer `format` than known | Pack skipped with a clear message |
| Old packs | A converter could write textures and simple shapes. Model code cannot be converted automatically |
| Existing libraries | GeckoLib reads these files, but would be a new required mod. Not proposed |

Open: how much drawing time it costs on 1.12.2, and whether two animation layers are enough. Both need a small trial before the format is fixed.
