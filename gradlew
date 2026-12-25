- name: Setup Gradle
  uses: gradle/actions/setup-gradle@v4
  with:
    gradle-version: 8.5

- name: Build Debug APK
  run: |
    if [ -f "./gradlew" ]; then
      chmod +x ./gradlew
      ./gradlew assembleDebug --stacktrace
    else
      gradle assembleDebug --stacktrace
    fi
