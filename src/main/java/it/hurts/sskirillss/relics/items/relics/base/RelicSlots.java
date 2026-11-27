package it.hurts.sskirillss.relics.items.relics.base;

import baubles.api.expanded.BaubleExpandedSlots;

/**
 * Maps the upstream Curios slot ids to Baubles Expanded slot types.
 */
public final class RelicSlots {
    public static final String BACK = BaubleExpandedSlots.capeType;
    public static final String BELT = BaubleExpandedSlots.beltType;
    public static final String FEET = "feet";
    public static final String HANDS = BaubleExpandedSlots.gauntletType;
    public static final String HEAD = BaubleExpandedSlots.headType;
    public static final String NECKLACE = BaubleExpandedSlots.amuletType;
    public static final String RING = BaubleExpandedSlots.ringType;
    public static final String CHARM = BaubleExpandedSlots.charmType;

    private RelicSlots() {
    }

    /**
     * Registers missing types and guarantees a minimum number of slots per type. Must run in pre-init.
     */
    /**
     * Upstream Curios slot of each wearable relic (from its data/curios/tags/item/*.json), by item name.
     */
    private static final java.util.Map<String, String> CURIO_SLOTS = new java.util.HashMap<>();

    static {
        for (var name : new String[]{"midnight_mantle", "leafy_mantle", "glitchy_mantle", "ghostly_mantle"})
            CURIO_SLOTS.put(name, "back");
        for (var name : new String[]{"kinetic_belt", "hunting_belt"})
            CURIO_SLOTS.put(name, "belt");
        for (var name : new String[]{"roller_skate", "springy_boot", "cut_glass_boot"})
            CURIO_SLOTS.put(name, "feet");
        for (var name : new String[]{"piglin_mask", "chef_hat"})
            CURIO_SLOTS.put(name, "head");
        for (var name : new String[]{"reflective_necklace", "jellyfish_necklace"})
            CURIO_SLOTS.put(name, "necklace");

        CURIO_SLOTS.put("experience_disperser", "charm");
        CURIO_SLOTS.put("ring_of_the_seven_deadly_sins", "ring");
    }

    /**
     * The upstream Curios slot of a relic by its item name, or {@code null}.
     */
    public static String curioSlotOf(String itemName) {
        return CURIO_SLOTS.get(itemName);
    }

    public static void register() {
        // Older Baubles Expanded builds do not know the feet slot yet.
        BaubleExpandedSlots.tryRegisterType(FEET);

        BaubleExpandedSlots.tryAssignSlotsUpToMinimum(HEAD, 1);
        BaubleExpandedSlots.tryAssignSlotsUpToMinimum(NECKLACE, 1);
        BaubleExpandedSlots.tryAssignSlotsUpToMinimum(BACK, 1);
        BaubleExpandedSlots.tryAssignSlotsUpToMinimum(BELT, 1);
        BaubleExpandedSlots.tryAssignSlotsUpToMinimum(RING, 2);
        BaubleExpandedSlots.tryAssignSlotsUpToMinimum(FEET, 1);
        BaubleExpandedSlots.tryAssignSlotsUpToMinimum(CHARM, 1);
    }

    public static String fromCurio(String curio) {
        return switch (curio) {
            case "back" -> BACK;
            case "belt" -> BELT;
            case "feet" -> FEET;
            case "hands" -> HANDS;
            case "head" -> HEAD;
            case "necklace" -> NECKLACE;
            case "ring" -> RING;
            case "charm" -> CHARM;
            default -> BaubleExpandedSlots.universalType;
        };
    }
}
