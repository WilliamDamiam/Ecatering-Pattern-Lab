package vn.edu.patterrnsdemo.structural.Facade;

import java.util.HashSet;
import java.util.Set;

public class StockService
{
    private final Set<String> reservedCarts = new HashSet<>();
    private int availableServings = 1;

    public synchronized String deductStock(String cartId)
    {
        if (reservedCarts.contains(cartId))
        {
            throw new IllegalStateException("Giỏ hàng " + cartId + " đã được đặt.");
        }
        if (availableServings == 0)
        {
            throw new IllegalStateException("Không đủ nguyên liệu cho giỏ hàng " + cartId + ".");
        }

        reservedCarts.add(cartId);
        availableServings--;
        return "   -> [StockService] Đã giữ nguyên liệu cho giỏ " + cartId
                + " · còn " + availableServings + " suất\n";
    }
}
