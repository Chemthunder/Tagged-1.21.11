package org.apostasy.tagged.core.index;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import org.apostasy.tagged.core.Tagged;
import org.apostasy.tagged.core.util.Combat;
import org.apostasy.tagged.core.util.Tag;
import org.apostasy.tagged.core.util.Tags;

import java.util.function.Consumer;

/**
 * @author Chemthunder
 */
public interface TaggedAttachmentTypes {
    AttachmentType<Tag> TAG = register("tag",
            builder -> builder
                    .persistent(Tag.CODEC)
                    .syncWith(Tag.STREAM_CODEC, AttachmentSyncPredicate.all())
                    .initializer(() -> Tags.DEFAULT)
                    .copyOnDeath()
    );

    AttachmentType<Combat> COMBAT = register("combat",
            builder -> builder
                    .persistent(Combat.CODEC)
                    .syncWith(Combat.STREAM_CODEC, AttachmentSyncPredicate.all())
                    .initializer(() -> new Combat(null, 0))
                    .copyOnDeath()
    );

    static void init() {}

    private static <V> AttachmentType<V> register(String name, Consumer<AttachmentRegistry.Builder<V>> consumer) {
        return AttachmentRegistry.create(Tagged.id(name), consumer);
    }
}
