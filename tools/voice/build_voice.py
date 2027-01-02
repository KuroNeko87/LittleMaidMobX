"""Makes the voice of the mod from Amitaro's archive.

    python tools/voice/build_voice.py amitarovoice_20261225_01.zip

The archive is free on https://amitaro.net/voice/voice_dl/serifzip/. Needs Python 3.9 and ffmpeg. The result is written
to private-assets, which Git ignores, because the clips may be in the mod but not be offered by themselves.
"""
import pathlib
import subprocess
import sys
import tempfile
import zipfile

here = pathlib.Path(__file__).resolve()
target = here.parents[2] / "private-assets/assets/lmreengaged/voice"


def main(archive):
    cast = {}
    for line in (here.parent / "cast.txt").read_text("utf-8").splitlines():
        if line.strip() and not line.startswith("#"):
            event, clips = line.split("=")
            cast[event.strip()] = clips.split()
    with zipfile.ZipFile(archive) as source:
        entries = {}
        for entry in source.namelist():
            if entry.endswith(".wav"):
                entries.setdefault(entry.rsplit("/", 1)[-1][:-4], entry)
        missing = sorted({clip for clips in cast.values() for clip in clips} - set(entries))
        if missing:
            sys.exit("Not in the archive: " + " ".join(missing))
        folder = target / "amitaro"
        folder.mkdir(parents=True, exist_ok=True)
        for old in folder.iterdir():
            old.unlink()
        count = 0
        with tempfile.TemporaryDirectory() as work:
            for event, clips in cast.items():
                # To the mod, goodnight1.ogg and goodnight2.ogg are two versions of "goodnight".
                for number, clip in enumerate(clips, 1):
                    wave = pathlib.Path(work, "clip.wav")
                    wave.write_bytes(source.read(entries[clip]))
                    # A little quieter, like other voice packs. Nothing else is changed. The same clip always gives the same file.
                    subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", wave, "-af", "volume=-3dB", "-ac", "1", "-ar", "44100",
                                    "-map_metadata", "-1", "-fflags", "+bitexact", "-flags:a", "+bitexact", "-serial_offset", "1",
                                    "-c:a", "libvorbis", "-q:a", "2", folder / ("%s%d.ogg" % (event, number))], check=True)
                    count += 1
        for readme in ("Readme.txt", "Readme_en.txt"):
            entry = next(e for e in source.namelist() if e.endswith("/" + readme))
            (target / ("Amitaro_" + readme)).write_bytes(source.read(entry))
    lines = ["# Voice: Amitaro's Voice Material Studio (https://amitaro.net/)", "LivingVoiceRate=0.3"]
    lines += ["se_%s=%s" % (event, "amitaro." + event) for event in cast]
    (target / "littleMaidMob.cfg").write_text("\n".join(lines) + "\n", "utf-8")
    print(count, "files for", len(cast), "events,", sum(f.stat().st_size for f in folder.iterdir()) // 1024, "KB")


main(sys.argv[1])
