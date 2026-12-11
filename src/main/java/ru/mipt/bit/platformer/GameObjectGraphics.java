package ru.mipt.bit.platformer;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.utils.Disposable;

/**
 * Internal infrastructure abstraction for rendering a game object.
 * It is deliberately not an application port because its contract
 * depends directly on LibGDX types.
 */
public interface GameObjectGraphics extends Disposable {

    void render(Batch batch);
}
