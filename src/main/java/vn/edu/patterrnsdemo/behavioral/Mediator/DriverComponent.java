package vn.edu.patterrnsdemo.behavioral.Mediator;

public class DriverComponent
{
    private final OrderMediator mediator;

    public DriverComponent(OrderMediator mediator)
    {
        this.mediator = mediator;
    }

    public String reportArrived()
    {
        return mediator.notify(
                OrderMediator.Event.DRIVER_ARRIVED,
                "Tài xế đã đến điểm giao hàng."
        );
    }

    public String receiveMessage(String message)
    {
        return "   -> [Tài xế] Nhận thông tin: "
                + message
                + "\n";
    }
}