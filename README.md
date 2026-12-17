# DiscordRPC-Fabric

Discord Rich Presence for a Fabric mod, built on [discord-game-sdk4j](https://github.com/JnCrMx/discord-game-sdk4j).

`RPC.java` is the whole implementation. It shows whether the player is in the main menu, singleplayer or multiplayer, and uses the player's head as the small image. Set your own Discord application ID and image names in it.

Tested on Fabric 1.21.11. Older versions may need changes.

## Gradle

```gradle
repositories {
    mavenCentral()
    maven { url 'https://jitpack.io/' }
}

dependencies {
    modImplementation 'com.github.JnCrMx:discord-game-sdk4j:master-SNAPSHOT'
    include 'com.github.JnCrMx:discord-game-sdk4j:master-SNAPSHOT'
}
```

## Maven

```xml
<repository>
    <id>sonatype-snapshots</id>
    <url>https://s01.oss.sonatype.org/content/repositories/snapshots/</url>
    <snapshots>
        <enabled>true</enabled>
    </snapshots>
</repository>

<dependency>
    <groupId>com.github.JnCrMx</groupId>
    <artifactId>discord-game-sdk4j</artifactId>
    <version>master-SNAPSHOT</version>
</dependency>
```

## Older versions

- [1.21](https://github.com/larroxtv/DiscordRPC-Fabric/tree/1.21)
- [1.21.10](https://github.com/larroxtv/DiscordRPC-Fabric/tree/1.21.10)
