# Blaksey&#39;s Tools

## Setup

For setup instructions, please see the [Fabric Documentation page](https://docs.fabricmc.net/develop/getting-started/creating-a-project#setting-up) related to the IDE that you are using.

## Download a playable mod JAR

Pushes and pull requests run the build checks. Only manual runs upload a JAR.

1. Open the [build workflow](https://github.com/Blaksey/minecraft-tools/actions/workflows/build.yml), click **Run workflow**, choose a branch and confirm.
2. When the run succeeds, open its summary and copy the **Download the mod JAR** link.
3. On the gaming PC, sign in to GitHub with an account that has read access to this repository. Download the JAR and replace the previous Blaksey's Tools JAR in the Minecraft profile's `mods` folder.

The link expires according to the repository's artifact retention settings. Run the workflow again for a fresh download.

## License

This template is available under the CC0 license. Feel free to learn from it and incorporate it in your own projects.
