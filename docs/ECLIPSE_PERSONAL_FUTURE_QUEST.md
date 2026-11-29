# Eclipse import and JAR build — Personal Future Quest

## Import into Eclipse

1. Clone or download the repository.
2. In Eclipse, choose **File → Import → Existing Projects into Workspace**.
3. Select the repository root directory.
4. Import **Matrixgame-PersonalFutureQuest**.
5. Set the project JRE to Java 17 or newer if Eclipse does not resolve the JavaSE-17 container automatically.

The project intentionally compiles only `matrixgame.personalquest` from the repository's `src` and `tests` folders. Other Matrixgame modules remain outside this focused project configuration.

## Build and run tests locally

From the repository root with JDK 17+:

```powershell
New-Item -ItemType Directory -Force build\personalquest\classes | Out-Null
New-Item -ItemType Directory -Force build\personalquest\tests | Out-Null
javac -encoding UTF-8 -d build\personalquest\classes src\matrixgame\personalquest\*.java
javac -encoding UTF-8 -cp build\personalquest\classes -d build\personalquest\tests tests\matrixgame\personalquest\*.java
java -Djava.awt.headless=true -cp build\personalquest\classes;build\personalquest\tests matrixgame.personalquest.PersonalFutureQuestSelfTest
java -Djava.awt.headless=true -cp build\personalquest\classes;build\personalquest\tests matrixgame.personalquest.QuestLearningStoreSelfTest
jar --create --file build\personalquest\PersonalFutureQuest.jar -C build\personalquest\classes .
```

In PowerShell, quote the classpath when needed:
`-cp "build\personalquest\classes;build\personalquest\tests"`.

The JAR is a reusable library JAR; it intentionally has no Main-Class because the module is a component, not a standalone desktop application.

## Privacy and sharing

The private Properties file is not part of this project and must remain outside the repository. Only the generic source code and synthetic tests belong in Git. Public share cards are reviewed by a person before publication.
