# Changelog

All notable changes to this project will be documented in this file.
The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/), and this project adheres
to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Restored the DimStorage integration, for DimStorage 10.0.2

### Fixed
- `setChannel` of a dimensional chest returning true without changing the channel

## [26.1.2-0.1.0] - 2026-12-28

First release of the unofficial port, based on Advanced Peripherals 0.8.3a.

### Added
- ME Bridge support for the AdvancedAE Quantum Computer: crafting tasks on it are tracked, and `craftItem`/`craftFluid` with its name submit the job to it
- ME Bridge support for ExtendedAE: the ME Extended Drive shows up in `getDrives`, infinity and void cells show up in `getCells` and `getDrives` (new `cellType` field), and the precise, mod and tag storage buses count towards the external storage functions
- Oritech nuclear reactor integration: the reactor controller is an `oritech_reactor` peripheral with `isFormed`, `getHeat`, `getMaxHeat`, `getWarningThreshold`/`setWarningThreshold`, `getActiveRods`, `getSafeModeCooldown`, `getEnergy`, `getEnergyCapacity` and `getComponents` (heat, pulses and fuel of every component)
- Oritech machine integration: processing machines and fuel generators are `oritech_machine` peripherals with `isWorking`, `isEnabled`/`setEnabled` (turn a machine off without a redstone addon), `isFormed`, `getProgress`, `getRecipe` (inputs, outputs, fluids and time with the current upgrades), `getEnergyUsage` and `getUpgrades`
- Oritech drone port integration: drone ports are `oritech_drone_port` peripherals with `isFormed`, `getTarget`/`setTarget` (choose the destination without a target designator), `getStatus`, `isSending`, `getIncoming` (the delivery on its way), `getFlightEnergy` and `isEnabled`/`setEnabled`
- Oritech particle accelerator integration: the accelerator is an `oritech_particle_accelerator` peripheral with `isRunning`, `getParticle` (speed, item, position and next gate of the particle in the ring) and `getLastExitedParticle`
- Guide book pages for the Smart Glasses and their modules, Keyboard, Smart Chestplate, Distance and Fluid Detector, Smart Rail, turtle upgrades and the Oritech integration
- Players have the Curios head slot, so Smart Glasses can be worn together with a helmet without another mod adding the slot

### Changed
- Ported to Minecraft 26.1.2 and NeoForge 26.1.2.130
- Villager trades are now data-driven (`villager_trade` / `trade_set`) and still follow the config
- Worn Smart Glasses look like glasses instead of a helmet, and are also visible in the Curios slot

### Removed
- Temporarily disabled the Minecolonies, Mekanism, Create and DimStorage integrations, including the Colony Integrator and the Gas Detector

### Fixed
- A mod integration failing to load because the mod is installed in an unsupported version crashing the game; only that integration is now skipped
- ME and RS Bridge throwing an error instead of reporting "not connected" when a computer used them before they joined a network
- RS Bridge staying part of the Refined Storage network after it was broken
- RS Bridge `getCraftingTasks` throwing an error while a job was still being calculated
- ME Bridge `getDrives` reporting wrong byte totals
- Chunks of chunky turtles staying loaded forever when their forced chunk record was lost
- Environment detector following the config option of another peripheral
- Smart Glasses replacing an installed module when an item was inserted into its slot
- Smart Glasses overlay `getGuiSize` returning 0 when the module was installed while wearing the glasses
- Items on the Smart Glasses overlay being darker than normal
- Smart Glasses overlay showing the inside of blocks and drawing them upside down on the GUI
- Smart Chestplate `smartHandSuckItem` only picking up a single item with an empty hand
- Guide book links to the wiki, and pages of bridges showing up without their storage mod

## [1.21.1-0.8.3a] - 2026-12-27
- Update compatibility to CC: Tweaked 1.122.0.
- Allow ME/RS bridges to check progress and cancel all crafting jobs.
- [#858] Add Advanced AE quantum CPU compatibility for ME Bridge.
- Add lerp interpolation support to rectangle and box overlay object sizes.
- [#843] Improve Refined Storage crafting job tracking logic.
- Chat Box now falls back to literal text when formatted JSON fails to parse.
- [#861] Set CC: Tweaked as an optional dependency on CurseForge.
- [#853] Fix `getPlayer` crashing when a player is in a team without a color.
- [#854] Fix ME Bridge continuously scanning inventory when no AE disk cell is present in the network.
- [#856] Fix AE Disk Cell creating new ComputerCraft disks on simulated insertions and improve disk lookup performance.
- [#859] Fix immutable set collector crash on ME Bridge crafting jobs.
- [#869] Fix AE2 + Mekanism chemical support in ME Bridge (filtering, stack parsing, and NPE when stored amount is 0).
- Fix `enableComputerScientistTrades` config option not working.
- Fix overlay objects lerping when initially created.
- [#860] Fix inverted `canAttackBlock` check in Smart Chestplate `smartHandDig`.
- [#867] Fix Smart Hand `setPos` failing to pass wrapped position tables.
- Fix Smart Glasses falsely triggering unequip from non-head slots and ignore cosmetic Curios slots.
- [#862] Fix potential deadlock in peripheral data storage.
- [#865] Fix automata core `warpToPoint` teleporting turtles into blocked targets; now returns `Target is blocked` without using fuel.

## [1.21.1-0.8.2a] - 2026-10-04
- \[Breaking Change\] All overlay objects can draw on both in world or on GUI now. Use `gui` field to differ the render space.
- Add Smart Chestplate that may perform various operations via smartglasses (in-dev, not final textures, feedback welcome!)
- We investigated a more efficient way to build Distance Detector, now it will use amethyst instead of diamond!
- Make overlay objects fields update smoother by adding lerp ability.
- Add `smartglasses.getOwner()` to directly get wearer's information without player detector.
- Add `dimension` field to entity info. #834
- Fix some AE2 addons may return `null` FuzzyMode and crash the game. #833
- Fix some BlockEntity may crash client due to FakeLevel.
- Fix potion related item recipes are impossible to craft.
- Fix ME Bridge constantly refreshing disks when an empty AEDiskCell is inserted.
- Fix ME Bridge may not detect AEDiskCell insertion.
- Fix Smart Glasses may eat peripherals, and reset unexpectedly inside curios slots.

## [1.21.1-0.8.1a] - 2026-09-06
- `scanEntities` on envrionment detector now can detect specific type of entities by passing the entity type or tag ID as an arugment.
- `player_interaction` event will return block position along with block states.
- Fix chatbox crash when using `/say` command in server interface.
- Fix villager trades incorrect emerald price.
- Fix ME bridge crash when AE2things is not installed.
- Allow render simple block entity (e.g. chest) with overlay module.
- Fix world crash when ME bridge broke with an unfinished crafting job.

## [1.21.1-0.8.0a] - 2026-08-16
Thanks to @zyxkad and his amazing work in the last year, we were finally able to release AP 0.8 after several years of work.
This includes a bunch of new peripherals, an overhaul to the ME and RS Bridge, our new smart glasses and much more.
Please read the changelogs for the [0.8a release](https://docs.advanced-peripherals.de/0.8/changelogs/0.8/) for more details.