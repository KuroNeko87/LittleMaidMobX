# Files that are only in the released JARs

Some pictures may be in the released JARs but not in this repository (D-8.3-03). They are in the folder `private-assets`, which Git ignores. The path inside is the path in the JAR:

```
private-assets/assets/lmreengaged/textures/items/transfer_contract.png
```

| File | Size | From |
|---|---|---|
| `transfer_contract.png` | 16 x 16 | `icon389.png`, the rolled contract with the red ribbon from [1000+ Fantasy RPG Icons](https://finalbossblues.itch.io/icons) by finalbossblues |

With the file, the build puts it in the JAR instead of ours. Without it, ours in `src/main/resources` is used, so everybody can build the mod.

## The voice

The lines of [Amitaro](https://amitaro.net/) may be in a mod, if her readme is with them and she is named, but the clips must not be offered by themselves (D-8.3-06). So they are not in the repository.

1. Get her [free archive](https://amitaro.net/voice/voice_dl/serifzip/). Do not unpack it.
2. `python tools/voice/build_voice.py amitarovoice_20261225_01.zip` writes the voice to `private-assets/assets/lmreengaged/voice`. It needs ffmpeg.

[cast.txt](../../tools/voice/cast.txt) says which line she speaks when. The same archive always gives the same files. The build must say "The voice is in the JAR".

She wants to hear about it, at best within a month after the release, in Japanese.

## For a release

The folder stays where it is when you change the branch, so once is enough for both. In a fresh clone, copy the file there first.

1. On `main`: `gradlew clean build -Prelease=true`. It must say "The bought picture is used". It stops if the file is missing.
2. Take the JAR with `-cleanroom-` from `build/libs` **before** the next step, which empties the folder.
3. The same on `1.12.2-forge`. Take the JAR with `-forge-`.
4. Both JARs contain `LICENSE.md` and `THIRD_PARTY_ASSETS.md`.

## It must never get into Git

Every build asks Git, and stops if the picture or the folder is known there. To ask without building: `gradlew checkPrivateAssets`.

Git knows it, but it was not pushed yet? Take the commit back. Was it pushed? Deleting the file is not enough, because it stays in the history. The maintainer decides what to do.

## Another bought picture

1. Put one of our own with the same path into `src/main/resources`, so that the public source is complete.
2. Put the bought one into `private-assets`, and its path into `boughtPictures` in `build.gradle`.
3. Name it in [THIRD_PARTY_ASSETS.md](../../THIRD_PARTY_ASSETS.md), in the credits of the README, and in the table above.
4. Do all this on both branches.
