package vn.edu.patterrnsdemo.structural.Bridge;

import java.util.List;

public class MeatMenu extends MenuAbstraction
{
    private static final List<String> DISHES = List.of("Gà nướng", "Cơm sườn", "Bò lúc lắc");

    public MeatMenu(DisplayPlatform platform)
    {
        super(platform);
    }

    @Override
    public String display()
    {
        return platform.renderUI("Thực đơn mặn", DISHES);
    }
}
