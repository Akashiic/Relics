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
