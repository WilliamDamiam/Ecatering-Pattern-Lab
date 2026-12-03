package vn.edu.patterrnsdemo.creational.abstractfactory;

public class AsianMenuFactory implements MenuFactory
{
    @Override
    public Food createFood()
    {
        return new AsianFood();
    }

    @Override
    public Drink createDrink()
    {
        return new AsianDrink();
    }
}
