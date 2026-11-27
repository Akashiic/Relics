package it.hurts.sskirillss.relics.items.relics.base.data.research;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.joml.Vector2f;

@Data
@AllArgsConstructor
public class StarData {
    private int index;

    private int x;
    private int y;

    public Vector2f getPos() {
        return new Vector2f(x, y);
    }
}