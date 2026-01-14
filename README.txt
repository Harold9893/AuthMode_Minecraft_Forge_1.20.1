AuthMod
Credits & Authorship

AuthMod is an independent Minecraft mod developed by
Harold Arciniegas (Harold9893).

This mod was created using the Minecraft Forge modding framework and follows
Forge’s official development standards and tooling.
AuthMod is not affiliated with Mojang Studios or the Minecraft Forge project.

Part of this project includes adaptations and localization to Spanish, aimed at
supporting Spanish-speaking players and mod developers who require a clearer and
more accessible experience.

Development Framework

This project is built on Minecraft Forge and follows the standard Forge MDK
(Mod Development Kit) installation methodology.

During setup, small patches are applied to the vanilla MCP (Minecraft Coder Pack)
source code, allowing access to the required data structures and hooks needed to
develop a functional and stable mod.

Note:
These patches are built against un-renamed MCP source code (also known as
SRG names). As a result, they may not be directly readable when compared
against de-obfuscated or renamed source code.

Setup Process

==================================================

Step 1

Open your command line and navigate to the directory where the project ZIP file
was extracted.

Step 2 – Choose your IDE
Eclipse

Run:
gradlew genEclipseRuns
(./gradlew genEclipseRuns on macOS/Linux)

Open Eclipse → Import → Existing Gradle Project → Select the project folder
(Alternatively, run gradlew eclipse to generate the project files.)

IntelliJ IDEA

Open IntelliJ IDEA and import the project.

Select the build.gradle file and allow Gradle to import it.

Run:
gradlew genIntellijRuns
(./gradlew genIntellijRuns on macOS/Linux)

Refresh the Gradle project if required.

If any libraries are missing or issues occur:

Run gradlew --refresh-dependencies to refresh the local cache.

Run gradlew clean to reset the environment (this does not affect your code),
then repeat the setup process.

Mapping Names

==================================================

By default, the MDK is configured to use official Mojang mapping names for methods
and fields within the Minecraft codebase. These mappings are governed by a specific
license.

All mod developers should review and comply with this license.
If you do not agree with it, alternative community-provided mappings can be configured
in the build.gradle file.

License reference:
https://github.com/MinecraftForge/MCPConfig/blob/master/Mojang.md

Localization Note

==================================================

AuthMod includes Spanish-language adaptations intended to make mod usage,
configuration, and development more accessible to Spanish-speaking users.

Developers are free to further extend or modify these translations according to
their project needs, while respecting the original licenses.

Additional Resources

==================================================

Forge Documentation:
https://mcforge.readthedocs.io/en/latest/gettingstarted/

LexManos – Forge Installation Video:
https://www.youtube.com/watch?v=8VEdtQLuLO0

Forge Forums:
https://forums.minecraftforge.net/

Forge Discord:
https://discord.gg/UvedJ9m

License & Disclaimer

AuthMod is distributed as an independent mod.
Minecraft is a trademark of Mojang Studios.
Minecraft Forge and MCP are used under their respective licenses.
