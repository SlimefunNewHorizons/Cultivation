package dev.sefiraat.cultivation.implementation.utils;

import dev.sefiraat.sefilib.entity.display.DisplayGroup;
import dev.sefiraat.sefilib.entity.display.builders.BlockDisplayBuilder;
import dev.sefiraat.sefilib.entity.display.builders.ItemDisplayBuilder;
import dev.sefiraat.sefilib.entity.display.builders.TextDisplayBuilder;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Levelled;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.TextDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;

import javax.annotation.Nonnull;

public final class DisplayGroupGenerators {

    private DisplayGroupGenerators() {
        throw new IllegalStateException("Utility class");
    }

    private static void addTaggedDisplay(@Nonnull DisplayGroup displayGroup, @Nonnull String name, @Nonnull Display display) {
        display.getPersistentDataContainer().set(Keys.DISPLAY_ENTITY, PersistentDataType.STRING, displayGroup.getParentUUID().toString());
        displayGroup.addDisplay(name, display);
    }

    public static DisplayGroup generateCrossedCropStickGroup(@Nonnull Location location) {
        final DisplayGroup displayGroup = generateCropStickGroup(location);
        addTaggedDisplay(displayGroup,
            "flat_z_1",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0, 1, -0.43))
                .setItemStack(new ItemStack(Material.STICK))
                .setTransformation(Transformations.STICK_FLAT_Z_ALIGN.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "flat_z_2",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0, 1, 0.5))
                .setItemStack(new ItemStack(Material.STICK))
                .setTransformation(Transformations.STICK_FLAT_Z_ALIGN.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "flat_x_1",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0.45, 1, 0))
                .setItemStack(new ItemStack(Material.STICK))
                .setTransformation(Transformations.STICK_FLAT_X_ALIGN.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "flat_x_2",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(-0.35, 1, 0))
                .setItemStack(new ItemStack(Material.STICK))
                .setTransformation(Transformations.STICK_FLAT_X_ALIGN.getTransformation())
                .build(displayGroup)
        );
        return displayGroup;
    }

    public static DisplayGroup generateCropStickGroup(@Nonnull Location location) {
        final DisplayGroup displayGroup = new DisplayGroup(location, 0, 0);
        addTaggedDisplay(displayGroup,
            "standing_1",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(-0.45, 0.5, -0.47))
                .setItemStack(new ItemStack(Material.STICK))
                .setTransformation(Transformations.STICK_POINT_UPRIGHT.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "standing_2",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0.37, 0.5, -0.47))
                .setItemStack(new ItemStack(Material.STICK))
                .setTransformation(Transformations.STICK_POINT_UPRIGHT.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "standing_3",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0.37, 0.5, 0.47))
                .setItemStack(new ItemStack(Material.STICK))
                .setTransformation(Transformations.STICK_POINT_UPRIGHT.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "standing_4",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(-0.45, 0.5, 0.47))
                .setItemStack(new ItemStack(Material.STICK))
                .setTransformation(Transformations.STICK_POINT_UPRIGHT.getTransformation())
                .build(displayGroup)
        );
        return displayGroup;
    }

    public static DisplayGroup generateCloche(@Nonnull Location location) {
        final DisplayGroup displayGroup = new DisplayGroup(location, 1.5f, 0.5f);
        addTaggedDisplay(displayGroup,
            "cloche_base",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0, 0.5, 0))
                .setItemStack(new ItemStack(Material.STRIPPED_MANGROVE_LOG))
                .setTransformation(Transformations.CLOCHE_BASE.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "cloche_glass",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0, 1.25, 0))
                .setItemStack(new ItemStack(Material.GLASS))
                .setTransformation(Transformations.CLOCHE_GLASS.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "cloche_dirt",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0, 0.85, 0))
                .setItemStack(new ItemStack(Material.DIRT))
                .setTransformation(Transformations.CLOCHE_DIRT.getTransformation())
                .build(displayGroup)
        );
        return displayGroup;
    }

    public static void addPlantToCloche(@Nonnull DisplayGroup displayGroup) {
        addTaggedDisplay(displayGroup,
            "plant",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0, 1.25, 0))
                .setTransformation(Transformations.CLOCHE_GLASS.getTransformation())
                .setItemStack(new ItemStack(Material.SMALL_DRIPLEAF))
                .build(displayGroup)
        );
    }

    public static void removePlantFromCloche(@Nonnull DisplayGroup displayGroup) {
        displayGroup.killDisplay("plant");
    }

    /** Removes older groups of this kind (or emptied ones) at the same spot, so a rebuild never stacks copies. */
    public static void removeStaleGroups(@Nonnull Location centre, @Nonnull String childName) {
        for (org.bukkit.entity.Entity entity : centre.getWorld()
            .getNearbyEntities(centre, 0.1, 0.1, 0.1, found -> found instanceof org.bukkit.entity.Interaction)) {
            DisplayGroup group = DisplayGroup.fromInteraction((org.bukkit.entity.Interaction) entity);
            if (group != null && (group.getDisplays().isEmpty() || group.getDisplays().containsKey(childName))) {
                group.remove();
            }
        }
    }

    public static DisplayGroup generatePlant(@Nonnull Location location) {
        final DisplayGroup displayGroup = new DisplayGroup(location);
        addTaggedDisplay(displayGroup,
            "plant",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0, 0.5, 0))
                .setTransformation(Transformations.DEFAULT_TRANSFORMATION.getTransformation())
                .setItemStack(new ItemStack(Material.SMALL_DRIPLEAF))
                .build(displayGroup)
        );
        return displayGroup;
    }

    public static DisplayGroup generateBush(@Nonnull Location location) {
        final DisplayGroup displayGroup = new DisplayGroup(location);
        addTaggedDisplay(displayGroup,
            "bush",
            new BlockDisplayBuilder()
                .setGroupParentOffset(new Vector(-0.5, 0, -0.5))
                .setBlockData(Material.SWEET_BERRY_BUSH.createBlockData())
                .build(displayGroup)
        );
        return displayGroup;
    }

    public static void setBushAge(@Nonnull DisplayGroup displayGroup, int age) {
        BlockDisplay blockDisplay = (BlockDisplay) displayGroup.getDisplays().get("bush");
        BlockData blockData = blockDisplay.getBlock();
        if (blockData instanceof Ageable ageable) {
            ageable.setAge(age);
            blockDisplay.setBlock(ageable);
        }
    }

    public static void addItemsToPlant(@Nonnull DisplayGroup displayGroup, @Nonnull Material material) {
        addItemsToPlant(displayGroup, new ItemStack(material));
    }

    public static void purgeOrphanedDisplaysAt(@Nonnull Location location) {
        if (location.getWorld() == null) {
            return;
        }
        Location center = location.clone().add(0.5, 0.5, 0.5);
        for (org.bukkit.entity.Entity entity : location.getWorld().getNearbyEntities(center, 0.65, 0.9, 0.65)) {
            if (entity instanceof Display && entity.getPersistentDataContainer().has(Keys.DISPLAY_ENTITY, PersistentDataType.STRING)) {
                entity.remove();
            }
        }
    }

    public static void addItemsToPlant(@Nonnull DisplayGroup displayGroup, @Nonnull ItemStack itemStack) {
        // Prevent leaking stacked drop_1/drop_2/drop_3 ItemDisplay entities when refreshed.
        removeItemsFromPlant(displayGroup);
        addTaggedDisplay(displayGroup,
            "drop_1",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0.32, 0.08, 0.32))
                .setItemStack(itemStack)
                .setTransformation(Transformations.PLANT_HANGING_DROP.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "drop_2",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(-0.32, 0.39, -0.32))
                .setItemStack(itemStack)
                .setTransformation(Transformations.PLANT_HANGING_DROP.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "drop_3",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(-0.32, 0.64, 0.32))
                .setItemStack(itemStack)
                .setTransformation(Transformations.PLANT_HANGING_DROP.getTransformation())
                .build(displayGroup)
        );
    }

    public static void addItemsToBush(@Nonnull DisplayGroup displayGroup, @Nonnull Material material) {
        addItemsToBush(displayGroup, new ItemStack(material));
    }

    public static void addItemsToBush(@Nonnull DisplayGroup displayGroup, @Nonnull ItemStack itemStack) {
        addTaggedDisplay(displayGroup,
            "drop_1",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0.32, 0.19, 0.32))
                .setItemStack(itemStack)
                .setTransformation(Transformations.PLANT_HANGING_DROP.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "drop_2",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(-0.32, 0.43, -0.32))
                .setItemStack(itemStack)
                .setTransformation(Transformations.PLANT_HANGING_DROP.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "drop_3",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(-0.32, 0.71, 0.32))
                .setItemStack(itemStack)
                .setTransformation(Transformations.PLANT_HANGING_DROP.getTransformation())
                .build(displayGroup)
        );
    }

    public static void removeItemsFromPlant(@Nonnull DisplayGroup displayGroup) {
        displayGroup.killDisplay("drop_1");
        displayGroup.killDisplay("drop_2");
        displayGroup.killDisplay("drop_3");
    }

    public static DisplayGroup generateBaseCounter(@Nonnull Location location) {
        final DisplayGroup displayGroup = new DisplayGroup(location, 1.01f, 1.01f);
        addTaggedDisplay(displayGroup,
            "counter_base",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0, 0.4, 0))
                .setItemStack(new ItemStack(Material.STRIPPED_DARK_OAK_LOG))
                .setTransformation(Transformations.COUNTER_BODY.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "counter_top",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0, 0.8, 0))
                .setItemStack(new ItemStack(Material.WHITE_CONCRETE))
                .setTransformation(Transformations.COUNTER_TOP.getTransformation())
                .build(displayGroup)
        );
        return displayGroup;
    }

    public static DisplayGroup generateChoppingCounter(@Nonnull Location location) {
        DisplayGroup displayGroup = generateBaseCounter(location);
        addTaggedDisplay(displayGroup,
            "chopping_board",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0.1, 0.9, 0.15))
                .setItemStack(new ItemStack(Material.POLISHED_BLACKSTONE))
                .setTransformation(Transformations.CHOPPING_BOARD.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "knife",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0.1, 0.95, 0.15))
                .setItemStack(new ItemStack(Material.IRON_SWORD))
                .setTransformation(Transformations.CHOPPING_BOARD_KNIFE.getTransformation())
                .build(displayGroup)
        );
        return displayGroup;
    }

    public static DisplayGroup generateBlenderCounter(@Nonnull Location location) {
        DisplayGroup displayGroup = generateBaseCounter(location);
        addTaggedDisplay(displayGroup,
            "blender_base",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(-0.3, 0.9, -0.3))
                .setItemStack(new ItemStack(Material.QUARTZ_BLOCK))
                .setTransformation(Transformations.BLENDER_BASE.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "blender_top",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(-0.3, 1.15, -0.3))
                .setItemStack(new ItemStack(Material.GLASS))
                .setTransformation(Transformations.BLENDER_TOP.getTransformation())
                .build(displayGroup)
        );
        return displayGroup;
    }

    public static DisplayGroup generateSlicingCounter(@Nonnull Location location) {
        DisplayGroup displayGroup = generateBaseCounter(location);
        addTaggedDisplay(displayGroup,
            "chopping_board",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0.2, 0.9, 0.3))
                .setItemStack(new ItemStack(Material.LAPIS_BLOCK))
                .setTransformation(Transformations.CHOPPING_BOARD_2.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "knife",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0.2, 0.95, 0.3))
                .setItemStack(new ItemStack(Material.SHEARS))
                .setTransformation(Transformations.CHOPPING_BOARD_KNIFE_2.getTransformation())
                .build(displayGroup)
        );
        return displayGroup;
    }

    public static DisplayGroup generateMashingCounter(@Nonnull Location location) {
        DisplayGroup displayGroup = generateBaseCounter(location);
        addTaggedDisplay(displayGroup,
            "bowl",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0.05, 0.92, 0.1))
                .setItemStack(new ItemStack(Material.COMPOSTER))
                .setTransformation(Transformations.MASHING_BOWL.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "masher",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0.1, 0.85, -0.3))
                .setItemStack(new ItemStack(Material.NETHERITE_HOE))
                .setTransformation(Transformations.MASHER.getTransformation())
                .build(displayGroup)
        );
        return displayGroup;
    }

    public static DisplayGroup generateGrindingCounter(@Nonnull Location location) {
        DisplayGroup displayGroup = generateBaseCounter(location);
        BlockData blockData = Material.CAULDRON.createBlockData();
        addTaggedDisplay(displayGroup,
            "bowl",
            new BlockDisplayBuilder()
                .setGroupParentOffset(new Vector(0.1, 0.82, -0.2))
                .setBlockData(blockData)
                .setTransformation(Transformations.GRINDING_BOWL.getTransformation(false))
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "bone",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(-0.1, 0.85, 0.3))
                .setItemStack(new ItemStack(Material.BONE))
                .setTransformation(Transformations.BONE.getTransformation())
                .build(displayGroup)
        );
        return displayGroup;
    }

    public static DisplayGroup generateOvenCounter(@Nonnull Location location) {
        DisplayGroup displayGroup = generateBaseCounter(location);
        addTaggedDisplay(displayGroup,
            "oven_door",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0, 0.34, 0.45))
                .setItemStack(new ItemStack(Material.POLISHED_BLACKSTONE))
                .setTransformation(Transformations.OVEN_DOOR.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "buttons",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0, 0.68, 0.45))
                .setItemStack(new ItemStack(Material.ACTIVATOR_RAIL))
                .setTransformation(Transformations.COOKING_BUTTONS.getTransformation())
                .build(displayGroup)
        );
        return displayGroup;
    }

    public static DisplayGroup generateFryingCounter(@Nonnull Location location) {
        DisplayGroup displayGroup = generateBaseCounter(location);
        addTaggedDisplay(displayGroup,
            "hob",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0, 0.85, 0))
                .setItemStack(new ItemStack(Material.TINTED_GLASS))
                .setTransformation(Transformations.FRY_HOB.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "hob_core",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0, 0.82, 0))
                .setItemStack(new ItemStack(Material.BLACK_CONCRETE))
                .setTransformation(Transformations.FRY_HOB_CORE.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "buttons",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0, 0.68, 0.45))
                .setItemStack(new ItemStack(Material.ACTIVATOR_RAIL))
                .setTransformation(Transformations.COOKING_BUTTONS.getTransformation())
                .build(displayGroup)
        );
        return displayGroup;
    }

    public static DisplayGroup generateBoilingCounter(@Nonnull Location location) {
        DisplayGroup displayGroup = generateFryingCounter(location);
        Levelled blockData = (Levelled) Material.WATER_CAULDRON.createBlockData();
        blockData.setLevel(3);
        addTaggedDisplay(displayGroup,
            "pot",
            new BlockDisplayBuilder()
                .setGroupParentOffset(new Vector(-0.15, 0.85, -0.15))
                .setBlockData(blockData)
                .setTransformation(Transformations.BOILING_POT.getTransformation(false))
                .build(displayGroup)
        );

        return displayGroup;
    }

    public static DisplayGroup generateFinishingCounter(@Nonnull Location location) {
        DisplayGroup displayGroup = generateBaseCounter(location);
        addTaggedDisplay(displayGroup,
            "hob",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0, 0.85, 0))
                .setItemStack(new ItemStack(Material.POLISHED_DIORITE))
                .setTransformation(Transformations.FRY_HOB.getTransformation())
                .build(displayGroup)
        );
        return displayGroup;
    }

    public static DisplayGroup generateGrillingCounter(@Nonnull Location location) {
        DisplayGroup displayGroup = generateBaseCounter(location);
        addTaggedDisplay(displayGroup,
            "grill_door",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0, 0.50, 0.45))
                .setItemStack(new ItemStack(Material.POLISHED_BLACKSTONE))
                .setTransformation(Transformations.GRILL_DOOR.getTransformation())
                .build(displayGroup)
        );
        addTaggedDisplay(displayGroup,
            "buttons",
            new ItemDisplayBuilder()
                .setGroupParentOffset(new Vector(0, 0.68, 0.45))
                .setItemStack(new ItemStack(Material.ACTIVATOR_RAIL))
                .setTransformation(Transformations.COOKING_BUTTONS.getTransformation())
                .build(displayGroup)
        );
        return displayGroup;
    }

    public static void addNameToGroup(@Nonnull DisplayGroup displayGroup, @Nonnull String name) {
        removeNameFromGroup(displayGroup);
        addTaggedDisplay(displayGroup,
            "name",
            new TextDisplayBuilder()
                .setGroupParentOffset(new Vector(0, 1.5, 0))
                .setBillboard(Display.Billboard.VERTICAL)
                .setLineWidth(100)
                .setSeeThrough(true)
                .setTextOpacity((byte) 40)
                .setTextAlignment(TextDisplay.TextAlignment.CENTER)
                .setText(name)
                .build(displayGroup)
        );
    }

    public static void removeNameFromGroup(@Nonnull DisplayGroup displayGroup) {
        displayGroup.killDisplay("name");
    }

    public static boolean hasName(@Nonnull DisplayGroup displayGroup) {
        return displayGroup.getDisplays().containsKey("name");
    }
}
