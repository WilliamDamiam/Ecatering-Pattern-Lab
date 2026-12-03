package vn.edu.patterrnsdemo.behavioral.ChainOfResponsibility;

public class AccountCheck extends OrderValidator
{
    @Override
    public boolean validate(
            OrderValidationRequest request,
            StringBuilder logBuilder)
    {
        String user = request.customer();
        logBuilder.append("[Mắt xích 1] Kiểm tra trạng thái tài khoản: ")
                .append(user)
                .append("\n");

        if (user == null || user.isBlank() || !request.accountActive())
        {
            logBuilder.append(
                    "   -> [NGẮT CHUỖI] Tài khoản không hợp lệ hoặc đã bị khóa.\n"
            );

            return false;
        }

        logBuilder.append(
                "   -> Tài khoản hợp lệ. Chuyển sang kiểm tra kho.\n"
        );

        return validateNext(
                request,
                logBuilder
        );
    }
}