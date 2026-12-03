package vn.edu.patterrnsdemo.structural.Decorator;

import java.util.Objects;

public abstract class ToppingDecorator implements MenuComponent
{
    protected final MenuComponent baseComponent;

    public ToppingDecorator(MenuComponent baseComponent)
    {
        this.baseComponent = Objects.requireNonNull(baseComponent, "baseComponent");
    }

    @Override
    public double getPrice()
    {
        return baseComponent.getPrice();
    }

    @Override
    public String getName()
    {
        return baseComponent.getName();
    }
}
