package vn.edu.patterrnsdemo.structural.Bridge;

import java.util.List;

public interface DisplayPlatform
{
    String renderUI();

    default String renderUI(String menuName, List<String> dishes)
    {
        return renderUI() + "\n    " + menuName + " · " + String.join(", ", dishes);
    }
}
