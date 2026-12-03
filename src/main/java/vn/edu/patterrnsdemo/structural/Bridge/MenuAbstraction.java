package vn.edu.patterrnsdemo.structural.Bridge;

import java.util.Objects;

public abstract class MenuAbstraction
{
    protected final DisplayPlatform platform;

    public MenuAbstraction(DisplayPlatform platform)
    {
        this.platform = Objects.requireNonNull(platform, "platform");
    }

    public abstract String display();
}
