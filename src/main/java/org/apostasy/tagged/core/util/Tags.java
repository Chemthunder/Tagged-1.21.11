package org.apostasy.tagged.core.util;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Chemthunder
 */
public interface Tags {
    Map<String, Tag> TAGS = new HashMap<>();

    Tag NO_PVP = create("no_pvp", "B");
    Tag IN_LORE = create("in_lore", "D");
    Tag DEFAULT = create("default", "E");

    private static Tag create(String name, String character) {
        Tag tag = new Tag(character);
        TAGS.put(name, tag);
        return tag;
    }
}
