package vn.edu.patterrnsdemo.behavioral.ChainOfResponsibility;

/** Dữ liệu kiểm tra cho một đơn đặt nhiều phần của cùng một món. */
public record OrderValidationRequest(
        String customer,
        boolean accountActive,
        int requestedPortions,
        int availablePortions,
        long amount,
        long walletBalance
) {
    public OrderValidationRequest {
        if (requestedPortions <= 0 || availablePortions < 0 || amount < 0 || walletBalance < 0) {
            throw new IllegalArgumentException("Số phần và số tiền không hợp lệ.");
        }
    }
}
