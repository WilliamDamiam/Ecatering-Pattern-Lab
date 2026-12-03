package vn.edu.patterrnsdemo.behavioral.State;

final class DeliveredState implements OrderState {
    @Override
    public String handleNext(OrderContext context) {
        return "   -> [State: Đã giao] Đơn đã hoàn tất.\n";
    }

    @Override
    public String handleCancel(OrderContext context) {
        return "   -> [State: Đã giao] Đơn đã hoàn tất nên không thể hủy.\n";
    }

    @Override
    public String getStateName() {
        return "ĐÃ GIAO";
    }
}
