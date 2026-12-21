# Melodify
Melodify is a local music player for Android and Meta Quest, built with Jetpack Compose and Media3.
It's currently in active development, so feel free to report any issues or suggestions.

## Android
Retrieve content from MediaStore and play music using Media3.

<p float="left">
  <img src="screenshot/home.png" width="25%" />
  <img src="screenshot/player.png" width="25%" />
  <img src="screenshot/lyrics.png" width="25%" />
</p>

## Meta Quest
Supports both 2D Panel and Immersive modes.

### Panel Mode
<p float="left">
  <img src="screenshot/quest_home.jpg" width="45%" />
  <img src="screenshot/quest_player.jpg" width="45%" />
</p>

### Immersive Mode
<p float="left">
  <img src="screenshot/quest_immersive.jpg" width="45%" />
</p>

### Code style
Run `./gradlew ktLintFormat` to automatically fix lint errors.
Run `./gradlew spotlessApply` to add copyright headers.

### Testing

1. Run `./gradlew allTest` to execute Android instrumented tests.
