# Contributing

Thanks for helping improve Morphe Download Helper.

## How changes are produced

This project is **vibe coded**: most changes are written with AI coding agents
from natural-language prompts, then reviewed, built, and tested by the maintainer.
AI-assisted pull requests are welcome, but they must include the same tests and
logs as any other change and will not be merged unreviewed. The maintainer remains
responsible for the final result. See
[How this project is built](README.md#how-this-project-is-built) for the short
version.

## Supporting the project

If you find this useful, you can buy me a coffee:

https://buymeacoffee.com/generalzyonix

## Before you start

- Search the existing issues before opening a new one.
- Keep changes focused. Separate unrelated fixes into separate pull requests.
- Do not include API keys, tokens, passwords, or personal data in code, logs, or
  screenshots.
- New user-facing strings go in `app/src/main/res/values/strings.xml` in English.
  See [TRANSLATING.md](TRANSLATING.md) for the translation workflow.

## Building and testing

Use the Gradle wrapper from the repository root:

```powershell
.\gradlew.bat :app:assembleIconDebug
.\gradlew.bat :app:testIconDebugUnitTest :app:testNoiconDebugUnitTest
```

Instrumentation tests need an emulator or device:

```powershell
.\gradlew.bat :app:connectedIconDebugAndroidTest
```

Both product flavors (`icon` and `noicon`) should build. Release builds are signed
with the debug key for sideloading.

For a release candidate, also run these manual smoke tests on a real device:

- **APKCube**: request an app that APKCube has. Confirm the result page
  advances to the version page, the Download button opens the verification
  dialog, and the bundle chooser starts the file after the hold check.
- **Source switch**: start a large Uptodown download, open **Switch source**,
  and choose APKCube. Confirm the old transfer stops before the new source
  starts and no old progress or hand-off races the new flow.
- **No-match switch**: choose a source that does not have the app. Confirm the
  “no match; continuing with the remaining sources” message appears.

## Pull requests

- Describe the user-visible change and how you tested it.
- Include logs or screenshots when they help explain a bug.
- Do not bump the version or create a release; the maintainer handles releases.
- For source changes, explain which site or API is involved and what happens when
  it is unavailable.

## Reporting bugs

Use the bug report template and include:

- Helper version, Android version, and device.
- Morphe version and the app/version being fetched.
- The relevant part of the sanitized helper log.
- Whether the request came from a resolver link, a source, or a manual import.
