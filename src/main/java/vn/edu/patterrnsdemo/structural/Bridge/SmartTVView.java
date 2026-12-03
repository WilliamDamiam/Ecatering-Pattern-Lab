package vn.edu.patterrnsdemo.structural.Bridge;

import java.util.List;
import java.util.Locale;

public class SmartTVView implements DisplayPlatform
{
    @Override
    public String renderUI()
    {
        return "[SmartTV] Hiển thị toàn màn hình với chữ cỡ lớn";
    }

    @Override
    public String renderUI(String menuName, List<String> dishes)
    {
        return renderUI() + "\n    " + menuName.toUpperCase(Locale.ROOT)
                + "\n    • " + String.join("\n    • ", dishes);
    }
}
