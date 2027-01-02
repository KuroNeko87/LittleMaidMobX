# Release checklist

Publication always needs the maintainer's approval.

- [ ] All priority 1 issues closed, each with a test that failed before the fix
- [ ] (Server passes on 0.7.14 and 0.7.21, client on 0.7.21) Dedicated server and client pass on every supported Cleanroom version
- [x] Both test worlds upgrade: 23 of 23 maids, nothing lost
- [x] No class of another project in the JAR. Sources table complete
- [ ] Every release: both JARs built with `-Prelease=true`, with the [bought pictures](PRIVATE_ASSETS.md) in them and not in Git
- [x] JAR manifest checked: name, ID, version, no missing entries
- [x] Built twice from a fresh clone with the same hash
- [x] Not on the page or in the JAR: private names, paths, tool references
- [x] README disclosure wording approved
- [ ] CurseForge: old files stay, licence and required loader stated, real screenshots, note under the illustrated banner as its rules require
- [ ] CurseForge: reward settings checked against the non-commercial licence
- [x] Release notes explain why 8.2.0 follows Firis's 9.3.8
- [x] Guide for upgrading, with "back up first"
- [x] Every change is in CHANGES.md with its reason
