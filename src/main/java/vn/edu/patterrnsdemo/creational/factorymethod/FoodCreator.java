package vn.edu.patterrnsdemo.creational.factorymethod;

public abstract class FoodCreator
{
    public abstract MenuItem factoryMethod();

    public final String createMenuEntry()
    {
        return "Món trên thực đơn: " + factoryMethod().getName();
    }
}
