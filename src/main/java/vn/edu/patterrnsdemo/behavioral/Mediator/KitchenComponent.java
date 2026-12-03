package vn.edu.patterrnsdemo.behavioral.Mediator;

public class KitchenComponent
{
    private final OrderMediator mediator;

    public KitchenComponent(OrderMediator mediator)
    {
        this.mediator = mediator;
    }

    public String finishCooking()
    {
        return mediator.notify(
                OrderMediator.Event.ORDER_READY,
                "Đơn ORD-777 đã nấu xong và sẵn sàng bàn giao."
        );
    }

    public String receiveMessage(String message)
    {
        return "   -> [Nhà bếp] Nhận thông tin: "
                + message
                + "\n";
    }
}