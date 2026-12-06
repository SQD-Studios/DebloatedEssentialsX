This is a fork of EssentialsX called DebloatedEssentialsX.

If you are using this, do **NOT** ask EssentialsX for support.

The official upstream repository for the original EssentialsX project is at https://github.com/EssentialsX/Essentials.

<div style="border-left: 4px solid #d97706; background: #fffbeb; color: #78350f; padding: 12px 16px; border-radius: 4px; margin: 16px 0;">
  <strong>⚠ Warning</strong><br>
  Some actions may not work as intented, as they're changed! If you notice such behaviour open an issue and we'll try to fix it
</div>

## Why use EssentialsX?

EssentialsX is a continuation of the Essentials plugin suite, updated to support modern Minecraft and Spigot versions.

It provides countless new features, performance enhancements and fixes that are not available in the original
Essentials or Spigot-Essentials. [For more details, see the wiki.](https://essentialsx.net/wiki/Improvements.html)

If you're coming from the original Essentials plugin, EssentialsX is a drop-in replacement for Essentials. It does,
however, have some new requirements:

* **EssentialsX requires Paper to run.** Other server software may work, but these are not tested
  by the team and we may not be able to help with any issues that occur.
* **EssentialsX currently supports Minecraft versions 1.21.11, 26.1.2, 26.2, and 26.3.**
* **EssentialsX currently requires Java 25 or higher.** We recommend using the latest Java version supported by your
  server software.
* **EssentialsX requires [Vault](http://dev.bukkit.org/bukkit-plugins/vault/) to enable using chat prefix/suffixes and
  group support from supported permissions plugins.**
    - **We recommend using [LuckPerms](https://luckperms.net) for permissions and groups.**
    - If you have an unsupported permissions plugin but still want to use wildcards, **enable `use-bukkit-permissions`
      in
      the configuration.** Otherwise, the plugin will fall back to config-based permissions.

## Building

To build EssentialsX, you need JDK 25 or higher installed on your system.

Clone this repository, then run the following command:

* On Linux or macOS: `./gradlew build`
* On Windows: `gradlew build`

You can then find builds of EssentialsX modules in the `jars/` directory.

### Running a test server

You can also run a test server from your development environment using the following command:

* On Linux or macOS: `./gradlew build :runServer`
* On Windows: `gradlew build :runServer`

Note the `:` - without it, you will run several servers at once, which will likely crash Gradle.

## Using DebloatedEssentialsX in your plugin

We aim to not change the original API, so you can look at their wiki here:
[wiki](https://essentialsx.net/wiki/Common-Issues.html#how-do-i-add-essentialsx-as-a-dependency).

## Support the DebloatedEssentialsX project

Want to help improve DebloatedEssentialsX? There are several ways you can support and contribute to the project.

### Donate to DebloatedEssentialsX

Donations allow us ~~to cover the costs of our infrastructure, and also~~ to enable us to keep updating
DebloatedEssentialsX with new
features and for new Minecraft versions.

You can support us with a one-off or monthly donation via [OpenCollective](https://opencollective.com/sqd-studios)

If you can't make a donation, don't worry! There are lots of other ways to contribute:

### Contributing directly to DebloatedEssentialsX

* Are you a developer? We're always happy to receive bug fixes and feature additions as pull requests.

See [CONTRIBUTING.md](https://github.com/EssentialsX/Essentials/blob/2.x/CONTRIBUTING.md) to find out more.
