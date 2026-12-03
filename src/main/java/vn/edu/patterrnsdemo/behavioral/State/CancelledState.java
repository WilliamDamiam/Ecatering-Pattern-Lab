package vn.edu.patterrnsdemo.behavioral.State;

final class CancelledState implements OrderState {
    @Override
    public String handleNext(OrderContext context) {
        return "   -> [State: Đã hủy] Đơn đã hủy nên không thể xử lý tiếp.\n";
    }

    @Override
    public String handleCancel(OrderContext context) {
        return "   -> [State: Đã hủy] Đơn đã được hủy trước đó.\n";
    }

    @Override
    public String getStateName() {
        return "ĐÃ HỦY";
    }
}
