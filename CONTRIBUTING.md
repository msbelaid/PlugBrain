# Contributing to PlugBrain!
PlugBrain is a free and open-source project. Since the app does not collect user data, your feedback and contributions are especially valuable.  

Everyone taking part in PlugBrain's issues, discussions and pull requests follows our [Code of Conduct](CODE_OF_CONDUCT.md).

There are many ways you can help:  

---

## Feedback
- Share your experience using the app.  
- Report problems you encounter.  
- Suggest features or improvements.  
Since no analytics are collected, your feedback is the best way for us to improve PlugBrain.  

---

## Translation
Help make PlugBrain available to more people around the world:  
1. Translate app strings in [`strings.xml`](app/src/main/res/values/strings.xml).  
2. Translate the stores metadata (Fastlane files):  
   - App description: `fastlane/metadata/android/<lang>/full_description.txt`  
   - Short description: `fastlane/metadata/android/<lang>/short_description.txt`  
   - Screenshots: `fastlane/metadata/android/<lang>/images/phoneScreenshots/`  

---

## Creating Issues
You can open an issue to:  
- Report a bug
- Suggest a new challenge  
- Request a feature or improvement  
- Ask a question about the project  

---

## Working on an Issue
- Check the [Issues](../../issues) tab for open tickets.  
- Comment on the ticket to let others know you're working on it.  

---

## Build from source
You need JDK 17 and the Android SDK (Android Studio installs both). Android 9 (API 28) or newer runs the app.

```bash
git clone https://github.com/msbelaid/PlugBrain.git
cd PlugBrain
./gradlew assembleDebug      # APK in app/build/outputs/apk/debug/
./gradlew installDebug       # install on a connected device or emulator
```

Or open the folder in Android Studio and press Run. The app has no backend, API keys or accounts to set up.

---

## Code checks
CI runs these on every pull request, so run them before you push:

```bash
./gradlew ktlintCheck   # formatting (./gradlew ktlintFormat fixes most of it)
./gradlew detekt        # static analysis: complexity, unused code, Compose conventions
./gradlew test
```

detekt checks every module with the shared config in [`config/detekt/detekt.yml`](config/detekt/detekt.yml), which builds on detekt's defaults and adds the [Compose rules](https://mrmans0n.github.io/compose-rules/). The report is written to `build/reports/detekt/detekt.html`.

There is no baseline: the code has zero findings, and a new finding fails the build. Fix it, or if the rule really doesn't fit, suppress it on that declaration with a short reason, for example `@Suppress("LongParameterList") // why`. Change `detekt.yml` only for rules that don't fit the whole project.

---

## Creating a new Challenge type
PlugBrain supports math challenges where the user must provide a numeric answer.  
You can scaffold a new challenge automatically using the Gradle generator:  

```bash
./gradlew generateChallenge -PchallengeName=MyNewChallenge
```
After running this command, your job is simply to update the generated Challenge model:
### Challenge model (MyNewChallenge.kt)
- Add any required fields
- Set the difficultyLevel property
- Implement the checkAnswer() function with your validation logic
- Override string() to define how the challenge is displayed

The challenge screen shows `string()` inside the design system's `PlugCard`, so no UI code is needed.

Note: At the moment, only numeric-answer challenges are supported.

### Example
PlugBrain supports math-like challenges where the user must provide a numeric answer.
In this challenge, the user is asked to count the number of stars displayed on screen.

You can scaffold a new challenge automatically using the Gradle generator:
```bash
./gradlew generateChallenge -PchallengeName=CountingChallenge
```

#### Update the Model
The generator will create a new file under `app.plugbrain.android.challenges.counting.CountingChallenge`.
Update it with the following fields:
```kotlin
class CountingChallenge : NumericalChallenge {
  val totalCircles: Int = Random.nextInt(3, 10)
  override fun checkAnswer(response: Int): Boolean {
    return response == totalCircles
  }
  override val difficultyLevel = 0
  override fun string() = "*".repeat(totalCircles)
}
```

