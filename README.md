# Aspectr

A minecraft mod to adjust aspect ratio in game without changing system/monitor settings, also supports most clients or instances with custom renderers such as OneClient with Celeritas and Cera or the Sodium mod.

## Features

- Only changes aspect ratio of the world. Mouse input and GUI isn't changed. 
- The aspect ratio is changed in game only, no need to adjust system/monitor settings.
- Press apostrophe(') on the keyboard to open a vanilla-like menu to adjust aspect ratio. It includes a slider to adjust the aspect ratio from 0.75 to 2.40.
- There are presets in the menu. Preset values includes 4:3, 5:4, 1:1, and native. Native is what aspect ratio the computer/monitor originally set to.
- All changes in config is saved. It won't reset when reopening Minecraft. 

## Notes

- Specific hardcoded shader FOV or effects that directly pulls the aspect ratio of the window will not be stretched.
- For Forge 1.8.9: Java paths in build.gradle and gradle.properties needs to be changed after cloning.
- Higher versions are in dev, they will be out in a few days.

## Credits & License

- Created by **Ayydpz**
- Released under the **AGPL-3.0 License**
