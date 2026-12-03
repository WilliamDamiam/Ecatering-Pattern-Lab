package vn.edu.patterrnsdemo.structural.Bridge;

import java.util.List;

public class WebsiteView implements DisplayPlatform
{
    @Override
    public String renderUI()
    {
        return "[Website] Hiển thị bằng danh mục Tab ngang";
    }

    @Override
    public String renderUI(String menuName, List<String> dishes)
    {
        return renderUI() + "\n    " + menuName + "  >  " + String.join("  |  ", dishes);
    }
}
