# Packaging pDiablo for F-Droid

This is an upstream packaging candidate. Inclusion in the main index requires a separate review. No published F-Droid listing is implied.

* Android ID is `me.pdiablo.poker`. The app module uses the `fdroid` flavor. Its only runtime dependency is the Android platform.
* Source tags follow `vMAJOR.MINOR.PATCH`. The release recipe is [metadata/me.pdiablo.poker.yml](metadata/me.pdiablo.poker.yml). Store descriptions, screenshots, icons and changelogs are in [fastlane](../fastlane/metadata/android/).
* The offline quiz starts immediately, works in airplane mode, and needs no account. The optional online button opens a closed-source service in an external browser. The recipe declares **NonFreeNet**. The website edition has its own source set and package ID.
* The standard F-Droid signing workflow is intended. No signing material, binary APKs or prebuilt app libraries are required. The Gradle wrapper JAR is the upstream Gradle 8.11.1 wrapper. Its SHA-256 is `2db75c40782f5e8ba1fc278a5574bab070adccb2d21ca5a6e5ed840888448046`.

## Review checklist

1. Check the [inclusion policy](https://f-droid.org/en/docs/Inclusion_Policy/). New apps normally need six months of public development. If proposing earlier, include verifiable evidence of actual app users or another applicable exception. Never supply personal player data.
2. Follow the [build instructions](../README.md) from a clean tag. Verify the trainer launches offline. Check that rotating after a guess keeps the same cards and score. Inspect the optional browser link and check the APK permissions with Android Build Tools.
3. In a fork of [fdroiddata](https://gitlab.com/fdroid/fdroiddata), copy the YAML file into the top-level metadata directory. Confirm the release tag resolves to the intended source revision. Prefer the corresponding full commit hash when submitting the recipe.
4. Run these commands in the configured fdroiddata checkout with fdroidserver installed. The build server or GitLab CI provides the reference build environment.

```sh
fdroid lint -f me.pdiablo.poker
fdroid checkupdates me.pdiablo.poker
fdroid scanner -e me.pdiablo.poker:3
fdroid build --test me.pdiablo.poker:3
```

5. Open a metadata merge request following the [submission guide](https://f-droid.org/en/docs/Submitting_to_F-Droid_Quick_Start_Guide/). Include the tag, source link, license, privacy notes, test results and any eligibility evidence.

## Updates

Development commits update main. Only release tags are candidates for the store. Increment both Gradle version fields, add the matching numbered fastlane changelogs, refresh the recipe, run the tests and publish a new immutable version tag. F-Droid checks qualifying tags after acceptance.
