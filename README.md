# Book of Dragons (Fabric, Minecraft 26.3)

Needs: JDK 25, Gradle 9.6.0, Fabric Loader >= 0.19.3, Fabric API for 26.3.

Build:   gradle wrapper --gradle-version 9.6.0   (once)   then   ./gradlew build
Jar:     build/libs/book-of-dragons-1.0.0.jar  -> put in your mods folder with Fabric API.
Dev run: ./gradlew runClient

If the build fails, the versions in gradle.properties (loom_version, fabric_api_version) are the first
thing to bump to whatever fabricmc.net/develop lists for 26.3.
