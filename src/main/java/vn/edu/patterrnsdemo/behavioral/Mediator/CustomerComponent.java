package vn.edu.patterrnsdemo.behavioral.Mediator;

public class CustomerComponent
{
    private final OrderMediator mediator;

    public CustomerComponent(OrderMediator mediator)
    {
        this.mediator = mediator;
    }

    public String requestChangeDish()
    {
        return mediator.notify(
                OrderMediator.Event.DISH_CHANGE_REQUESTED,
                "Khách hàng yêu cầu đổi món trong đơn ORD-777."
        );
    }

    public String receiveMessage(String message)
    {
        return "   -> [Khách hàng] Nhận thông tin: "
                + message
                + "\n";
    }
}