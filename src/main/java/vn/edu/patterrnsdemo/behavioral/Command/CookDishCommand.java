package vn.edu.patterrnsdemo.behavioral.Command;

import java.util.Objects;

public class CookDishCommand implements KitchenCommand
{
    private final String dishName;
    private final int quantity;
    private final Chef chefReceiver;

    public CookDishCommand(
            String dishName,
            int quantity,
            Chef chefReceiver)
    {
        String name = Objects.requireNonNull(dishName, "Tên món ăn không được null.").strip();
        if (name.isEmpty() || quantity <= 0)
        {
            throw new IllegalArgumentException("Tên món và số phần ăn phải hợp lệ.");
        }
        this.dishName = name;
        this.quantity = quantity;
        this.chefReceiver = Objects.requireNonNull(chefReceiver, "Chef không được null.");
    }

    @Override
    public String execute()
    {
        return chefReceiver.cookDish(dishName, quantity);
    }
}