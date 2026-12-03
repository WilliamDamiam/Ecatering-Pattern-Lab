package vn.edu.patterrnsdemo.behavioral.ChainOfResponsibility;

public class BalanceCheck extends OrderValidator
{
    @Override
    public boolean validate(
            OrderValidationRequest request,
            StringBuilder logBuilder)
    {
        logBuilder.append(
                        "[Mắt xích 3] Hóa đơn / số dư ví (VND): "
                )
                .append(request.amount())
                .append(" / ")
                .append(request.walletBalance())
                .append('\n');

        if (request.amount() > request.walletBalance())
        {
            logBuilder.append(
                    "   -> [NGẮT CHUỖI] Số dư ví không đủ để thanh toán.\n"
            );

            return false;
        }

        logBuilder.append(
                "   -> Số dư ví hợp lệ. Đơn hàng vượt qua toàn bộ chuỗi kiểm duyệt.\n"
        );

        return validateNext(
                request,
                logBuilder
        );
    }
}