package vn.edu.patterrnsdemo.structural.Flyweight;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class TagFactory
{
    private static final ConcurrentMap<TagKey, IngredientTag> CACHE = new ConcurrentHashMap<>();

    private TagFactory()
    {
    }

    public static IngredientTag getTag(
            String tagName,
            String iconUrl,
            String warningMessage)
    {
        TagKey key = new TagKey(tagName, iconUrl, warningMessage);
        return CACHE.computeIfAbsent(key, state ->
                new IngredientTag(state.tagName(), state.iconUrl(), state.warningMessage()));
    }

    public static int getTotalTags()
    {
        return CACHE.size();
    }

    private record TagKey(String tagName, String iconUrl, String warningMessage)
    {
    }
}
