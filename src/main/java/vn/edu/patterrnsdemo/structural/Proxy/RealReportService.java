package vn.edu.patterrnsdemo.structural.Proxy;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;

public class RealReportService implements ReportService
{
    private static final Map<Integer, Integer> REVENUE_BY_STORE = Map.of(
            101, 45_000_000,
            102, 62_400_000
    );

    @Override
    public String viewRevenueReport(int storeId)
    {
        Integer revenue = REVENUE_BY_STORE.get(storeId);
        if (revenue == null)
        {
            throw new IllegalArgumentException("Cửa hàng " + storeId + " chưa có báo cáo.");
        }
        String amount = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(revenue);
        return "   -> [RealReportService] Doanh thu cửa hàng "
                + storeId
                + ": " + amount + "đ\n";
    }
}
