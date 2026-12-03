package vn.edu.patterrnsdemo.structural.Proxy;

public class AccessControlProxy implements ReportService
{
    private final RealReportService realService;
    private final String userRole;
    private final int ownedStoreId;

    public AccessControlProxy(String userRole)
    {
        this(userRole, 0);
    }

    public AccessControlProxy(String userRole, int ownedStoreId)
    {
        this.realService = new RealReportService();
        this.userRole = userRole;
        this.ownedStoreId = ownedStoreId;
    }

    @Override
    public String viewRevenueReport(int storeId)
    {
        if (!hasPermission(storeId))
        {
            throw new SecurityException(
                    "Truy cập bị từ chối: vai trò "
                            + userRole
                            + " không có quyền xem doanh thu cửa hàng " + storeId + "."
            );
        }

        StringBuilder result = new StringBuilder();

        result.append("[Proxy] Vai trò ")
                .append(userRole)
                .append(" có quyền truy cập.\n");

        result.append("[Proxy] Chuyển tiếp yêu cầu đến RealReportService...\n");

        result.append(realService.viewRevenueReport(storeId));

        return result.toString();
    }

    private boolean hasPermission(int storeId)
    {
        return "ADMIN".equalsIgnoreCase(userRole)
                || ("STORE_OWNER".equalsIgnoreCase(userRole)
                    && ownedStoreId > 0 && ownedStoreId == storeId);
    }
}
