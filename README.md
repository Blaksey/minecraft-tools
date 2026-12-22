# Blaksey&#39;s Tools

## Setup

For setup instructions, please see the [Fabric Documentation page](https://docs.fabricmc.net/develop/getting-started/creating-a-project#setting-up) related to the IDE that you are using.

## Download a playable mod JAR

Open the [latest release](https://github.com/Blaksey/minecraft-tools/releases/latest) and download `blakseys-tools-<version>.jar` under **Assets**. Replace the previous Blaksey's Tools JAR in your Minecraft profile's `mods` folder. For a private repository, sign in with a GitHub account that has read access.

## Publish a release

1. Set `version` in `gradle.properties` to an unused version such as `0.1.0` and push the changes to GitHub.
2. Open the [build workflow](https://github.com/Blaksey/minecraft-tools/actions/workflows/build.yml), click **Run workflow**, select the branch and check **Publish a GitHub release**. Confirm the run.
3. After the build passes, the workflow tags the selected commit (for example, `v0.1.0`) and attaches the playable JAR to the release. Share the latest release link above.

Pushes, pull requests and manual runs with the checkbox cleared only run build checks.

## Roadmap

See the [elemental staff roadmap](docs/elemental-staff-roadmap.md) and [future improvements](docs/future-improvements.md).

## License

This template is available under the CC0 license. Feel free to learn from it and incorporate it in your own projects.
