package arnett.customItemsAPI.items.modules.callbacks.annotations.events;

import org.bukkit.event.EventPriority;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Called when a player interacts with a placement
 *
 * <blockquote>
 * <b>Parameters:</b><br><ol>
 *     <li><b>T</b> <i>placement instance interacted</i></li>
 *     <li><b>EquipmentSlot</b> <i>Hand used to interact with placeable</i></li>
 *     <li><b>Player</b> <i>Player responsible for interaction</i></li>
 * </ol></blockquote><br>
 *
 * <blockquote>
 * <b>Return:</b><br><ul>
 *     <li><b>N/A</b> <i>doesn't matter</i></li>
 * </ul></blockquote><br>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)

public @interface OnInteractWithPlacement {

    EventPriority priority() default EventPriority.NORMAL;

}
