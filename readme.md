Set local Ant paths in `build.properties` (copy `build.properties.example` and adjust the paths). This file is ignored by Git. The default `build` target always obfuscates the application before preverification and packaging.

Download ProGuard from [Guardsquare](https://github.com/Guardsquare/proguard/releases/tag/v7.10.0).

After changing `scripts/font.json`, run `ant generate-font` manually to regenerate `src/com/agent/nano/font/Font.java`, then run `ant build`. Font generation is deliberately not part of the build target and requires Node.js.