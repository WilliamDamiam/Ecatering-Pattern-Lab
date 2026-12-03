package vn.edu.patterrnsdemo.structural.Facade;

public class OrderFacade
{
    private final StockService stockService;
    private final SmsService smsService;
    private final InvoiceService invoiceService;

    public OrderFacade()
    {
        this.stockService = new StockService();
        this.smsService = new SmsService();
        this.invoiceService = new InvoiceService();
    }

    public String quickPlaceOrder(String cartId, String userId)
    {
        if (cartId == null || cartId.isBlank() || userId == null || userId.isBlank())
        {
            throw new IllegalArgumentException("Mã giỏ hàng và mã khách hàng là bắt buộc.");
        }

        StringBuilder result = new StringBuilder();

        result.append("[Facade] Bắt đầu Quick Checkout...\n");

        // Dừng trước khi xuất hóa đơn hoặc gửi thông báo nếu kho từ chối đặt hàng.
        try
        {
            result.append(stockService.deductStock(cartId));
        }
        catch (IllegalStateException exception)
        {
            return result.append("[Facade] Dừng đặt hàng · ")
                    .append(exception.getMessage())
                    .append("\n")
                    .toString();
        }

        // 2. Tạo hóa đơn
        result.append(invoiceService.generateInvoice(cartId));

        // 3. Gửi SMS thông báo
        result.append(smsService.sendNotification(userId));

        result.append("[Facade] Hoàn tất quy trình đặt hàng.\n");

        return result.toString();
    }
}
