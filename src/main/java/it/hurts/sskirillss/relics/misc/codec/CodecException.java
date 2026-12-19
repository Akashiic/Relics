package it.hurts.sskirillss.relics.misc.codec;

/**
 * Thrown when a value cannot be encoded to, or decoded from, NBT.
 */
public class CodecException extends RuntimeException {
    public CodecException(String message) {
        super(message);
    }

    public CodecException(String message, Throwable cause) {
        super(message, cause);
    }
}
