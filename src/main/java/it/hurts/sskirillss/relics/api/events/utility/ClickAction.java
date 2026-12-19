package it.hurts.sskirillss.relics.api.events.utility;

public enum ClickAction {
    PRIMARY,
    SECONDARY;

    public static ClickAction byButton(int button) {
        return button == 1 ? SECONDARY : PRIMARY;
    }
}
