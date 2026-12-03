package vn.edu.patterrnsdemo.structural.Adapter;

public class MomoPaymentAdapter implements OrderPayment
{
    // Adaptee - SDK MoMo bên thứ ba
    private final ThirdPartyMomoAPI momoSdk;

    public MomoPaymentAdapter()
    {
        this.momoSdk = new ThirdPartyMomoAPI();
    }

    @Override
    public String executePay(double amount)
    {
        if (!Double.isFinite(amount))
        {
            throw new IllegalArgumentException("Số tiền phải là một giá trị hữu hạn.");
        }

        // SDK mô phỏng chỉ nhận số đồng nguyên dương trong phạm vi int.
        long roundedAmount = Math.round(amount);
        if (roundedAmount <= 0 || roundedAmount > Integer.MAX_VALUE)
        {
            throw new IllegalArgumentException("Số tiền sau khi làm tròn nằm ngoài giới hạn của MoMo SDK.");
        }
        int convertedMoney = (int) roundedAmount;

        StringBuilder result = new StringBuilder();

        result.append("[Adapter] Nhận yêu cầu thanh toán: ")
                .append(amount)
                .append("đ\n");

        result.append("[Adapter] Chuyển đổi double -> int: ")
                .append(convertedMoney)
                .append("đ\n");

        // Gọi API không tương thích của bên thứ ba
        result.append(momoSdk.makeDeposit(convertedMoney));

        return result.toString();
    }
}
