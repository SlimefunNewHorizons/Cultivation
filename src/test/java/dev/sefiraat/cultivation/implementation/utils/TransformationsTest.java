package dev.sefiraat.cultivation.implementation.utils;

import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransformationsTest {

    /**
     * Regresion: en Paper 26.x PaperLib leia la version como 0 y no aplicaba el giro de 180 grados en Y de los
     * ItemDisplay, asi que las crop sticks salian espejadas y fuera de sus esquinas.
     */
    @Test
    void itemDisplaysAreTurnedAroundY() {
        Transformation base = Transformations.STICK_POINT_UPRIGHT.getTransformation(false);
        Transformation item = Transformations.STICK_POINT_UPRIGHT.getTransformation();

        Quaternionf expected = new Quaternionf(base.getRightRotation()).rotateY((float) Math.PI);
        assertTrue(expected.equals(item.getRightRotation(), 1.0e-6f));
        assertEquals(base.getLeftRotation(), item.getLeftRotation());
        assertEquals(base.getTranslation(), item.getTranslation());
        assertEquals(base.getScale(), item.getScale());
    }
}
