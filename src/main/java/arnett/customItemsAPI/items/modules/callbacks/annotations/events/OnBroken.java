package arnett.customItemsAPI.items.modules.callbacks.annotations.events;

import org.bukkit.event.EventPriority;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Called when a placement of this item is broken.
 *
 * <blockquote>
 * <b>Parameters:</b><br><ol>
 *     <li><b>T</b> <i>placement instance broken</i></li>
 *     <li><b>boolean</b> <i>does this breaking drop items?</i></li>
 * </ol></blockquote><br>
 *
 * <blockquote>
 * <b>Return:</b><br><ul>
 *     <li><b>N/A</b> <i>doesn't matter</i></li>
 * </ul></blockquote><br>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)

public @interface OnBroken {

    EventPriority priority() default EventPriority.NORMAL;

}
