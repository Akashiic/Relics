package it.hurts.sskirillss.relics.octolib.config.impl;

/**
 * A config object managed by {@link it.hurts.sskirillss.relics.octolib.config.ConfigManager}.
 */
public interface OctoConfig {
    /**
     * Called after the file was read. {@code object} is the freshly deserialized instance; the
     * registered instance has already received its values.
     */
    default void onLoadObject(Object object) {
    }
}
