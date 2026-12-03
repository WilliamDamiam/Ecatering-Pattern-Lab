package vn.edu.patterrnsdemo.behavioral.Mediator;

public interface OrderMediator {
    enum Event {
        DISH_CHANGE_REQUESTED,
        ORDER_READY,
        DRIVER_ARRIVED
    }

    String notify(Event event, String message);
}
