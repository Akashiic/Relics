package it.hurts.sskirillss.relics.items.compat;

/**
 * Modern {@code InteractionResult}.
 */
public enum InteractionResult {
    SUCCESS,
    CONSUME,
    CONSUME_PARTIAL,
    PASS,
    FAIL;

    public boolean consumesAction() {
        return this == SUCCESS || this == CONSUME || this == CONSUME_PARTIAL;
    }

    public static InteractionResult sidedSuccess(boolean client) {
        return client ? SUCCESS : CONSUME;
    }
}
