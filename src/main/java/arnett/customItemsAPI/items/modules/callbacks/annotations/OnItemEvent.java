package arnett.customItemsAPI.items.modules.callbacks.annotations;


import arnett.customItemsAPI.items.modules.callbacks.ItemEventPriority;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Callback indicator used for ItemLibrary.
 * Called when a specific event is fired involving this item.
 * (Listeners for these events are created manually, this system is a little deprecated but still works for now.
 * It gives more possibilities to the item libraries but is difficult to use so it remains,
 * although I much prefer the named callback types)
 *
 * <blockquote>
 * <b>Parameters:</b><br><ol>
 *     <li><b>(Specific Event Type)</b> <i>Used to identify what event this is hooked to.
 *     See listeners folder for specifics</i></li>
 *     <li><b>Any Other Parameters ... </b> <i>Any other parameters may be passed for specific tagged events.
 *     This mostly left out but some events have specific alternative tags, like @ItemEvent("interaction") for an onEntityExplode
 *     event passing an extra interaction parameter so you can know which interaction triggered the event,
 *     vs an @ItemEvent for an onEntityExplode event leaving out that extra parameter.
 *     There's no list for this, it's just kinda looking at code to see what extra tags exist and what
 *     parameters they carry, which is why it sucks</i></li>
 * </ol></blockquote><br>
 *
 * <blockquote>
 * <b>Return:</b><br><ul>
 *     <li><b>N/A</b> <i>Doesn't Matter</i></li>
 * </ul></blockquote><br>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface OnItemEvent {

    /**
     * @return Tag for identification used in case you want to have an alternative or more specific invocation
     */
    String value() default "";


    ItemEventPriority priority() default ItemEventPriority.NORMAL;

}
