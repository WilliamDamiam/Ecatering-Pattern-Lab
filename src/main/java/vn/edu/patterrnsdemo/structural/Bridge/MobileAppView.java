package vn.edu.patterrnsdemo.structural.Bridge;

import java.util.List;

public class MobileAppView implements DisplayPlatform
{
    @Override
    public String renderUI()
    {
        return "[Mobile App] Hiển thị bằng Grid View";
    }

    @Override
    public String renderUI(String menuName, List<String> dishes)
    {
        return renderUI() + "\n    " + menuName + "\n    ["
                + String.join("] [", dishes) + "]";
    }
}
