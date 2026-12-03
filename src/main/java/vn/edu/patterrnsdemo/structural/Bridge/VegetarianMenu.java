package vn.edu.patterrnsdemo.structural.Bridge;

import java.util.List;

public class VegetarianMenu extends MenuAbstraction
{
    private static final List<String> DISHES = List.of("Bún nấm", "Đậu hũ sả", "Gỏi cuốn chay");

    public VegetarianMenu(DisplayPlatform platform)
    {
        super(platform);
    }

    @Override
    public String display()
    {
        return platform.renderUI("Thực đơn chay", DISHES);
    }
}
