package vn.edu.patterrnsdemo.creational.abstractfactory;

public class WesternMenuFactory implements MenuFactory
{
    @Override
    public Food createFood()
    {
        return new WesternFood();
    }

    @Override
    public Drink createDrink()
    {
        return new WesternDrink();
    }
}
