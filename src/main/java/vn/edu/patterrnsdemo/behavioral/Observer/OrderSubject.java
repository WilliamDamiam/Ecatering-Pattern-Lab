package vn.edu.patterrnsdemo.behavioral.Observer;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class OrderSubject
{
    private final List<OrderObserver> observers = new ArrayList<>();

    private final String orderId;
    private String orderStatus = "Mới tạo";

    public OrderSubject(String orderId)
    {
        this.orderId = Objects.requireNonNull(orderId, "Mã đơn hàng không được null.");
    }

    public void attach(OrderObserver observer)
    {
        Objects.requireNonNull(observer, "Observer không được null.");
        if (!observers.contains(observer))
        {
            observers.add(observer);
        }
    }

    public void detach(OrderObserver observer)
    {
        observers.remove(observer);
    }

    public String setOrderStatus(String orderStatus)
    {
        String nextStatus = Objects.requireNonNull(orderStatus, "Trạng thái không được null.").strip();
        if (nextStatus.isEmpty())
        {
            throw new IllegalArgumentException("Trạng thái không được rỗng.");
        }
        if (this.orderStatus.equals(nextStatus))
        {
            return "[Subject] Trạng thái giữ nguyên. Không phát thông báo.\n";
        }
        this.orderStatus = nextStatus;
        return notifyObservers(nextStatus);
    }

    private String notifyObservers(String status)
    {
        StringBuilder sb = new StringBuilder();
        List<OrderObserver> recipients = List.copyOf(observers);

        sb.append("[Subject] Đơn hàng ")
                .append(orderId)
                .append(" chuyển trạng thái: ")
                .append(status)
                .append("\n");

        sb.append("[Subject] Thông báo đến ")
                .append(recipients.size())
                .append(" Observer...\n");

        for (OrderObserver observer : recipients)
        {
            sb.append(observer.update(status));
        }

        return sb.toString();
    }
}