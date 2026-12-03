package vn.edu.patterrnsdemo.behavioral.Mediator;

public class OrderMediatorHub implements OrderMediator
{
    private KitchenComponent kitchen;
    private DriverComponent driver;
    private CustomerComponent customer;

    public void setKitchen(KitchenComponent kitchen)
    {
        this.kitchen = kitchen;
    }

    public void setDriver(DriverComponent driver)
    {
        this.driver = driver;
    }

    public void setCustomer(CustomerComponent customer)
    {
        this.customer = customer;
    }

    @Override
    public String notify(Event event, String message)
    {
        return switch (event) {
            case ORDER_READY -> "[Mediator] Nhà bếp → Tài xế\n"
                    + (driver == null ? unavailable("Tài xế") : driver.receiveMessage(message));
            case DRIVER_ARRIVED -> "[Mediator] Tài xế → Khách hàng\n"
                    + (customer == null ? unavailable("Khách hàng") : customer.receiveMessage(message));
            case DISH_CHANGE_REQUESTED -> "[Mediator] Khách hàng → Nhà bếp\n"
                    + (kitchen == null ? unavailable("Nhà bếp") : kitchen.receiveMessage(message));
        };
    }

    private String unavailable(String recipient)
    {
        return "   -> Chưa thể chuyển tiếp. " + recipient + " chưa đăng ký.\n";
    }
}