package vn.edu.patterrnsdemo.behavioral.ChainOfResponsibility;

public class StockCheck extends OrderValidator
{
    @Override
    public boolean validate(
            OrderValidationRequest request,
            StringBuilder logBuilder)
    {
        logBuilder.append("[Mắt xích 2] Số phần cần / số phần có thể chế biến: ")
                .append(request.requestedPortions())
                .append(" / ")
                .append(request.availablePortions())
                .append('\n');

        if (request.requestedPortions() > request.availablePortions())
        {
            logBuilder.append(
                    "   -> [NGẮT CHUỖI] Nguyên liệu trong kho không đủ để xử lý đơn hàng.\n"
            );

            return false;
        }

        logBuilder.append(
                "   -> Kho đủ nguyên liệu. Chuyển sang kiểm tra số dư ví.\n"
        );

        return validateNext(
                request,
                logBuilder
        );
    }
}