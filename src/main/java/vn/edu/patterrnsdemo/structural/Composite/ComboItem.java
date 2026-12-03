package vn.edu.patterrnsdemo.structural.Composite;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class ComboItem implements MenuComponent
{
    private final String comboName;
    private final double discountRate;

    private final List<MenuComponent> children =
            new ArrayList<>();

    public ComboItem(String comboName)
    {
        this(comboName, 0.10);
    }

    public ComboItem(String comboName, double discountRate)
    {
        if (!Double.isFinite(discountRate) || discountRate < 0 || discountRate > 1)
        {
            throw new IllegalArgumentException("Mức giảm giá phải từ 0 đến 100%.");
        }
        this.comboName = comboName;
        this.discountRate = discountRate;
    }

    public void add(MenuComponent component)
    {
        Objects.requireNonNull(component, "component");
        if (component instanceof ComboItem combo && combo.contains(this))
        {
            throw new IllegalArgumentException("Không thể tạo vòng lặp trong cây combo.");
        }
        children.add(component);
    }

    public void remove(MenuComponent component)
    {
        children.remove(component);
    }

    public List<MenuComponent> getChildren()
    {
        return Collections.unmodifiableList(children);
    }

    @Override
    public String getName()
    {
        return comboName;
    }

    @Override
    public double getPrice()
    {
        double total = 0;

        for (MenuComponent component : children)
        {
            total += component.getPrice();
        }

        return total * (1 - discountRate);
    }

    private boolean contains(ComboItem target)
    {
        if (this == target)
        {
            return true;
        }
        for (MenuComponent child : children)
        {
            if (child instanceof ComboItem combo && combo.contains(target))
            {
                return true;
            }
        }
        return false;
    }
}
