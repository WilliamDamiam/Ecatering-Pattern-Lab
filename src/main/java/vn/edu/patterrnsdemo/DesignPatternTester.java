/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vn.edu.patterrnsdemo;

// ======================== BEHAVIORAL ========================

// Chain of Responsibility
import vn.edu.patterrnsdemo.behavioral.ChainOfResponsibility.AccountCheck;
import vn.edu.patterrnsdemo.behavioral.ChainOfResponsibility.BalanceCheck;
import vn.edu.patterrnsdemo.behavioral.ChainOfResponsibility.OrderValidationRequest;
import vn.edu.patterrnsdemo.behavioral.ChainOfResponsibility.OrderValidator;

// Command
import vn.edu.patterrnsdemo.behavioral.ChainOfResponsibility.StockCheck;
import vn.edu.patterrnsdemo.behavioral.Command.*;

// Interpreter
import vn.edu.patterrnsdemo.behavioral.Mediator.CustomerComponent;
import vn.edu.patterrnsdemo.behavioral.interpreter.Expression;
import vn.edu.patterrnsdemo.behavioral.interpreter.PromotionRuleInterpreter;

// Iterator
import vn.edu.patterrnsdemo.behavioral.Iterator.MenuCollection;
import vn.edu.patterrnsdemo.behavioral.Iterator.MenuIterator;

// Mediator
import vn.edu.patterrnsdemo.behavioral.Mediator.DriverComponent;
import vn.edu.patterrnsdemo.behavioral.Mediator.KitchenComponent;
import vn.edu.patterrnsdemo.behavioral.Mediator.OrderMediatorHub;

// Memento
import vn.edu.patterrnsdemo.behavioral.Memento.CateringEventOrder;
import vn.edu.patterrnsdemo.behavioral.Memento.OrderDraftStore;

// Observer
import vn.edu.patterrnsdemo.behavioral.Observer.CustomerApp;
import vn.edu.patterrnsdemo.behavioral.Observer.DriverApp;
import vn.edu.patterrnsdemo.behavioral.Observer.OrderObserver;
import vn.edu.patterrnsdemo.behavioral.Observer.OrderSubject;
import vn.edu.patterrnsdemo.behavioral.Observer.RestaurantAdminPage;

// State
import vn.edu.patterrnsdemo.behavioral.State.OrderContext;

// Strategy
import vn.edu.patterrnsdemo.behavioral.Strategy.DeliveryFeeCalculator;
import vn.edu.patterrnsdemo.behavioral.Strategy.EconomicalShipping;
import vn.edu.patterrnsdemo.behavioral.Strategy.ExpressShipping;
import vn.edu.patterrnsdemo.behavioral.Strategy.OffPeakShipping;

// Template Method
import vn.edu.patterrnsdemo.behavioral.TemplateMethod.DeliveryOrderProcessor;
import vn.edu.patterrnsdemo.behavioral.TemplateMethod.InStoreOrderProcessor;
import vn.edu.patterrnsdemo.behavioral.TemplateMethod.OrderProcessTemplate;

// Visitor
import vn.edu.patterrnsdemo.behavioral.visitor.DeliveryOrder;
import vn.edu.patterrnsdemo.behavioral.visitor.InStoreOrder;
import vn.edu.patterrnsdemo.behavioral.visitor.OrderElement;
import vn.edu.patterrnsdemo.behavioral.visitor.OrderReportVisitor;
import vn.edu.patterrnsdemo.behavioral.visitor.RevenueReportVisitor;
import vn.edu.patterrnsdemo.behavioral.visitor.TaxAuditVisitor;


// ======================== CREATIONAL ========================

// Abstract Factory
import vn.edu.patterrnsdemo.creational.abstractfactory.AsianDrink;
import vn.edu.patterrnsdemo.creational.abstractfactory.AsianFood;
import vn.edu.patterrnsdemo.creational.abstractfactory.AsianMenuFactory;
import vn.edu.patterrnsdemo.creational.abstractfactory.Drink;
import vn.edu.patterrnsdemo.creational.abstractfactory.Food;
import vn.edu.patterrnsdemo.creational.abstractfactory.MenuFactory;
import vn.edu.patterrnsdemo.creational.abstractfactory.WesternDrink;
import vn.edu.patterrnsdemo.creational.abstractfactory.WesternFood;
import vn.edu.patterrnsdemo.creational.abstractfactory.WesternMenuFactory;

// Builder
import vn.edu.patterrnsdemo.creational.builder.Order;

// Factory Method
import vn.edu.patterrnsdemo.creational.factorymethod.FoodCreator;
import vn.edu.patterrnsdemo.creational.factorymethod.RegularFoodCreator;
import vn.edu.patterrnsdemo.creational.factorymethod.SeasonalFoodCreator;

// Prototype
import vn.edu.patterrnsdemo.creational.prototype.MenuPrototypeManager;
import vn.edu.patterrnsdemo.creational.prototype.SpecialCombo;

// Singleton
import vn.edu.patterrnsdemo.creational.singleton.AppConfig;


// ======================== STRUCTURAL ========================

// Adapter
import vn.edu.patterrnsdemo.structural.Adapter.MomoPaymentAdapter;
import vn.edu.patterrnsdemo.structural.Adapter.OrderPayment;

// Bridge
import vn.edu.patterrnsdemo.structural.Bridge.DisplayPlatform;
import vn.edu.patterrnsdemo.structural.Bridge.MeatMenu;
import vn.edu.patterrnsdemo.structural.Bridge.MenuAbstraction;
import vn.edu.patterrnsdemo.structural.Bridge.MobileAppView;
import vn.edu.patterrnsdemo.structural.Bridge.SmartTVView;
import vn.edu.patterrnsdemo.structural.Bridge.VegetarianMenu;
import vn.edu.patterrnsdemo.structural.Bridge.WebsiteView;

// Composite
import vn.edu.patterrnsdemo.structural.Composite.ComboItem;
import vn.edu.patterrnsdemo.structural.Composite.MenuComponent;
import vn.edu.patterrnsdemo.structural.Composite.SingleItem;

// Decorator
import vn.edu.patterrnsdemo.structural.Decorator.BasicItem;
import vn.edu.patterrnsdemo.structural.Decorator.ExtraCheese;
import vn.edu.patterrnsdemo.structural.Decorator.ExtraEgg;

// Facade
import vn.edu.patterrnsdemo.structural.Facade.OrderFacade;

// Flyweight
import vn.edu.patterrnsdemo.structural.Flyweight.IngredientTag;
import vn.edu.patterrnsdemo.structural.Flyweight.TagFactory;

// Proxy
import vn.edu.patterrnsdemo.structural.Proxy.AccessControlProxy;
import vn.edu.patterrnsdemo.structural.Proxy.ReportService;

/**
 *
 * @author Dat
 */
public class DesignPatternTester
{

    public static String runTest(String patternName)
    {
        StringBuilder sb = new StringBuilder();
        sb.append("Kết Quả Kiểm Thử Mẫu Thiết Kế: ")
                .append(patternName.toUpperCase()).append("\n");
        switch (patternName)
        {
            case "Singleton":
            {
                AppConfig c1 = AppConfig.getInstance();
                AppConfig c2 = AppConfig.getInstance();

                sb.append("[1] DB kết nối: ")
                        .append(c1.getDatabaseUrl())
                        .append("\n");

                sb.append("[2] Thuế VAT mặc định: ")
                        .append(c1.getVatRate() * 100)
                        .append("%\n");

                sb.append("[3] Mã đối tượng 1: ")
                        .append(System.identityHashCode(c1))
                        .append("\n");

                sb.append("[4] Mã đối tượng 2: ")
                        .append(System.identityHashCode(c2))
                        .append("\n");

                sb.append("==> Đánh giá: ")
                        .append(c1 == c2 ? "PASS — Cùng một đối tượng"
                                : "FAIL — Khác đối tượng");

                break;
            }

            case "Abstract Factory":
            {
                sb.append("=== ABSTRACT FACTORY PATTERN ===\n");

                // 1. Tạo họ sản phẩm Thực đơn Á
                MenuFactory asianFactory = new AsianMenuFactory();

                Food asianFood = asianFactory.createFood();
                Drink asianDrink = asianFactory.createDrink();

                sb.append("[1] Thực đơn Á\n");
                sb.append("    Món ăn: ")
                        .append(asianFood.getName())
                        .append("\n");

                sb.append("    Đồ uống: ")
                        .append(asianDrink.getName())
                        .append("\n\n");

                // 2. Tạo họ sản phẩm Thực đơn Âu
                MenuFactory westernFactory = new WesternMenuFactory();

                Food westernFood = westernFactory.createFood();
                Drink westernDrink = westernFactory.createDrink();

                sb.append("[2] Thực đơn Âu\n");
                sb.append("    Món ăn: ")
                        .append(westernFood.getName())
                        .append("\n");

                sb.append("    Đồ uống: ")
                        .append(westernDrink.getName())
                        .append("\n\n");

                boolean pairedFamilies = asianFood instanceof AsianFood && asianDrink instanceof AsianDrink
                        && westernFood instanceof WesternFood && westernDrink instanceof WesternDrink;
                sb.append("==> Đánh giá: ").append(pairedFamilies
                        ? "PASS — Mỗi factory tạo đúng cặp món ăn và đồ uống của mình."
                        : "FAIL — Có sản phẩm được lấy từ sai họ.");

                break;
            }

            case "Factory Method":
            {
                sb.append("=== FACTORY METHOD PATTERN ===\n");

                FoodCreator seasonalCreator = new SeasonalFoodCreator();

                String seasonalEntry = seasonalCreator.createMenuEntry();

                sb.append("[1] Danh mục món theo mùa\n");
                sb.append("    Creator: SeasonalFoodCreator\n");
                sb.append("    ")
                        .append(seasonalEntry)
                        .append("\n\n");

                FoodCreator regularCreator = new RegularFoodCreator();

                String regularEntry = regularCreator.createMenuEntry();

                sb.append("[2] Danh mục món thường xuyên\n");
                sb.append("    Creator: RegularFoodCreator\n");
                sb.append("    ")
                        .append(regularEntry)
                        .append("\n\n");

                boolean correctEntries = seasonalEntry.endsWith("Summer Salad")
                        && regularEntry.endsWith("Beef Steak");
                sb.append("==> Đánh giá: ").append(correctEntries
                        ? "PASS — Cùng một quy trình tạo mục thực đơn gọi nhà tạo món tương ứng."
                        : "FAIL — Mục thực đơn hiển thị sai món.");

                break;
            }

            case "Builder":
            {
                sb.append("=== BUILDER PATTERN ===\n");

                var sourceItems = new java.util.ArrayList<>(java.util.List.of("Pizza", "Coca", "Burger"));
                Order.OrderBuilder builder = new Order.OrderBuilder("Nguyễn Văn A", sourceItems)
                        .setNote("Ít đá")
                        .setCouponCode("SALE20")
                        .setDeliveryTime("18:00")
                        .setGpsLocation("10.7769, 106.7009");
                sourceItems.clear();
                Order order = builder.build();
                Order nextOrder = builder.setNote("Không đá").build();

                sb.append("[1] Khách hàng: ")
                        .append(order.getCustomerName())
                        .append("\n");

                sb.append("[2] Danh sách món: ")
                        .append(order.getItems())
                        .append("\n");

                sb.append("[3] Ghi chú: ")
                        .append(order.getNote())
                        .append("\n");

                sb.append("[4] Mã giảm giá: ")
                        .append(order.getCouponCode())
                        .append("\n");

                sb.append("[5] Thời gian giao: ")
                        .append(order.getDeliveryTime())
                        .append("\n");

                sb.append("[6] Tọa độ GPS: ")
                        .append(order.getGpsLocation())
                        .append("\n\n");

                boolean independentOrders = order.getItems().size() == 3
                        && order.getNote().equals("Ít đá")
                        && nextOrder.getNote().equals("Không đá");
                sb.append("==> Đánh giá: ").append(independentOrders
                        ? "PASS — Đơn giữ danh sách món và tùy chọn tại thời điểm tạo."
                        : "FAIL — Thay đổi đầu vào hoặc builder đã làm đổi đơn.");

                break;
            }

            case "Prototype":
            {
                sb.append("=== PROTOTYPE PATTERN ===\n");

                // 1. Tạo Prototype gốc - thực đơn ngày hôm qua
                SpecialCombo familyCombo =
                        new SpecialCombo("Combo Gia Đình", 500000);

                familyCombo.addDish("Gà quay", 200000);
                familyCombo.addDish("Lẩu hải sản", 250000);
                familyCombo.addDish("Nước ngọt 1.5L", 50000);

                // 2. Đăng ký Prototype vào Manager
                MenuPrototypeManager manager =
                        new MenuPrototypeManager();

                manager.registerPrototype(
                        "FAMILY_COMBO",
                        familyCombo
                );

                sb.append("[1] Prototype gốc:\n");
                sb.append("    ")
                        .append(familyCombo)
                        .append("\n\n");

                // 3. Clone từ Prototype Manager
                SpecialCombo todayCombo =
                        (SpecialCombo) manager.createClone("FAMILY_COMBO");

                // 4. Thay đổi thông tin bản clone
                todayCombo.setComboName(
                        "Combo Gia Đình Khuyến Mãi"
                );

                todayCombo.setPrice(450000);

                // Thay đổi giá món con để kiểm tra Deep Copy
                todayCombo.getDishes()
                        .get(0)
                        .setPrice(180000);

                // Thêm món mới vào bản clone
                todayCombo.addDish(
                        "Trái cây dĩa",
                        60000
                );

                sb.append("[2] Bản Clone sau khi chỉnh sửa:\n");
                sb.append("    ")
                        .append(todayCombo)
                        .append("\n\n");

                // 5. Kiểm tra lại Prototype gốc
                sb.append("[3] Prototype gốc sau khi bản Clone thay đổi:\n");
                sb.append("    ")
                        .append(familyCombo)
                        .append("\n\n");

                // 6. Chứng minh món con không dùng chung object
                SpecialCombo nextCombo = (SpecialCombo) manager.createClone("FAMILY_COMBO");
                boolean deepCopy = familyCombo.getDishes().get(0) != todayCombo.getDishes().get(0)
                        && familyCombo.getDishes().get(0).getPrice() == 200000
                        && nextCombo.getDishes().get(0).getPrice() == 200000
                        && nextCombo.getDishes().size() == 3;

                sb.append("[4] Kiểm tra Deep Copy: ")
                        .append(deepCopy
                                ? "PASS - Các món con là object độc lập"
                                : "FAIL - Các món con đang dùng chung object")
                        .append("\n\n");

                sb.append("==> Đánh giá: ").append(deepCopy
                        ? "PASS — Chỉnh bản sao không đổi bản gốc hay bản sao tiếp theo."
                        : "FAIL — Dữ liệu món đã bị chia sẻ giữa các combo.");

                break;
            }

            case "Composite":
            {
                sb.append("=== COMPOSITE PATTERN ===\n");

                // 1. Các món đơn - Leaf
                MenuComponent burger =
                        new SingleItem("Burger", 50000);

                MenuComponent fries =
                        new SingleItem("Fries", 20000);

                MenuComponent coke =
                        new SingleItem("Coke", 15000);

                // 2. Combo con
                ComboItem combo1 =
                        new ComboItem("Combo 1");

                combo1.add(burger);
                combo1.add(fries);

                // 3. Combo lớn chứa cả Combo con và món đơn
                ComboItem combo2 =
                        new ComboItem("Combo Full");

                combo2.add(combo1);
                combo2.add(coke);

                sb.append("[1] Các món đơn:\n");

                sb.append("    Burger: ")
                        .append(burger.getPrice())
                        .append("đ\n");

                sb.append("    Fries: ")
                        .append(fries.getPrice())
                        .append("đ\n");

                sb.append("    Coke: ")
                        .append(coke.getPrice())
                        .append("đ\n\n");

                sb.append("[2] ")
                        .append(combo1.getName())
                        .append(":\n");

                sb.append("    (50000 + 20000) x 90% = ")
                        .append(combo1.getPrice())
                        .append("đ\n\n");

                sb.append("[3] ")
                        .append(combo2.getName())
                        .append(":\n");

                sb.append("    (")
                        .append(combo1.getPrice())
                        .append(" + ")
                        .append(coke.getPrice())
                        .append(") x 90% = ")
                        .append(combo2.getPrice())
                        .append("đ\n\n");

                sb.append("[4] Giá cuối cùng: ")
                        .append(combo2.getPrice())
                        .append("đ\n\n");

                boolean cycleRejected = false;
                try
                {
                    combo1.add(combo2);
                }
                catch (IllegalArgumentException exception)
                {
                    cycleRejected = true;
                    sb.append("[5] Thử đưa combo cha vào combo con · ")
                            .append(exception.getMessage()).append("\n\n");
                }

                boolean compositePassed = cycleRejected
                        && Math.abs(combo1.getPrice() - 63_000) < 0.01
                        && Math.abs(combo2.getPrice() - 70_200) < 0.01;
                sb.append("==> Đánh giá: ")
                        .append(compositePassed ? "Đạt" : "Không đạt")
                        .append(" - Composite Pattern cho phép ")
                        .append("xử lý món đơn và Combo thông qua cùng MenuComponent; ")
                        .append("ComboItem có thể chứa cả SingleItem và ComboItem, ")
                        .append("đồng thời tính giá đệ quy qua toàn bộ cấu trúc cây.");

                break;
            }

            case "Decorator":
            {
                sb.append("=== DECORATOR PATTERN ===\n");

                // Món gốc
                vn.edu.patterrnsdemo.structural.Decorator.MenuComponent burger =
                        new BasicItem("Burger", 50000);

                sb.append("[1] Món gốc:\n");
                sb.append("    Tên: ")
                        .append(burger.getName())
                        .append("\n");

                sb.append("    Giá: ")
                        .append(String.format("%,.0fđ", burger.getPrice()))
                        .append("\n\n");

                // Thêm phô mai
                vn.edu.patterrnsdemo.structural.Decorator.MenuComponent cheeseBurger =
                        new ExtraCheese(burger);

                sb.append("[2] Sau khi thêm phô mai:\n");
                sb.append("    Tên: ")
                        .append(cheeseBurger.getName())
                        .append("\n");

                sb.append("    Giá: ")
                        .append(String.format("%,.0fđ", cheeseBurger.getPrice()))
                        .append("\n\n");

                // Tiếp tục bọc thêm trứng
                vn.edu.patterrnsdemo.structural.Decorator.MenuComponent fullBurger =
                        new ExtraEgg(cheeseBurger);

                sb.append("[3] Sau khi thêm tiếp trứng ốp la:\n");
                sb.append("    Tên: ")
                        .append(fullBurger.getName())
                        .append("\n");

                sb.append("    Giá: ")
                        .append(String.format("%,.0fđ", fullBurger.getPrice()))
                        .append("\n\n");

                sb.append("[4] Món gốc sau khi thêm topping vẫn là ")
                        .append(burger.getName()).append(" · ")
                        .append(String.format("%,.0fđ", burger.getPrice())).append("\n\n");

                boolean decoratorPassed = burger.getName().equals("Burger")
                        && burger.getPrice() == 50_000
                        && cheeseBurger.getPrice() == 60_000
                        && fullBurger.getPrice() == 67_000
                        && fullBurger.getName().contains("Phô mai")
                        && fullBurger.getName().contains("Trứng ốp la");
                sb.append("==> Đánh giá: ")
                        .append(decoratorPassed ? "Đạt" : "Không đạt")
                        .append(" - Decorator Pattern cho phép ")
                        .append("bổ sung topping động tại Runtime; mỗi Decorator ")
                        .append("gọi hành vi của baseComponent trước rồi mới ")
                        .append("cộng thêm tên và giá của chính nó.");

                break;
            }
            case "Bridge":
            {
                sb.append("=== BRIDGE PATTERN ===\n");

                // Các Implementor - nền tảng hiển thị
                DisplayPlatform mobile = new MobileAppView();
                DisplayPlatform web = new WebsiteView();
                DisplayPlatform tv = new SmartTVView();

                // Kết hợp độc lập Menu và Platform
                MenuAbstraction vegetarianMobile =
                        new VegetarianMenu(mobile);

                MenuAbstraction vegetarianWeb =
                        new VegetarianMenu(web);

                MenuAbstraction meatMobile =
                        new MeatMenu(mobile);

                MenuAbstraction meatTV =
                        new MeatMenu(tv);

                String vegetarianMobileContent = vegetarianMobile.display();
                String vegetarianWebContent = vegetarianWeb.display();
                String meatMobileContent = meatMobile.display();
                String meatTvContent = meatTV.display();

                sb.append("[1] Thực đơn Chay trên Mobile:\n");
                sb.append("    ")
                        .append(vegetarianMobileContent)
                        .append("\n\n");

                sb.append("[2] Thực đơn Chay trên Website:\n");
                sb.append("    ")
                        .append(vegetarianWebContent)
                        .append("\n\n");

                sb.append("[3] Thực đơn Mặn trên Mobile:\n");
                sb.append("    ")
                        .append(meatMobileContent)
                        .append("\n\n");

                sb.append("[4] Thực đơn Mặn trên SmartTV:\n");
                sb.append("    ")
                        .append(meatTvContent)
                        .append("\n\n");

                boolean bridgePassed = vegetarianMobileContent.contains("Bún nấm")
                        && vegetarianWebContent.contains("Bún nấm")
                        && !vegetarianMobileContent.equals(vegetarianWebContent)
                        && meatMobileContent.contains("Gà nướng")
                        && meatTvContent.contains("Gà nướng")
                        && !meatMobileContent.equals(meatTvContent);
                sb.append("==> Đánh giá: ")
                        .append(bridgePassed ? "Đạt" : "Không đạt")
                        .append(" - Bridge Pattern tách ")
                        .append("Danh mục thực đơn khỏi Nền tảng hiển thị, ")
                        .append("cho phép hai nhánh mở rộng độc lập mà không ")
                        .append("làm bùng nổ số lượng lớp.");

                break;
            }

            case "Flyweight":
            {
                sb.append("=== FLYWEIGHT PATTERN ===\n");

                // 1. Yêu cầu các Tag dùng chung từ Factory
                IngredientTag vegetarianTag =
                        TagFactory.getTag(
                                "Chay",
                                "vegetarian.png",
                                "Phù hợp món chay"
                        );

                IngredientTag peanutTag =
                        TagFactory.getTag(
                                "Có Đậu Phộng",
                                "peanut.png",
                                "Cảnh báo dị ứng đậu phộng"
                        );

                IngredientTag spicyTag =
                        TagFactory.getTag(
                                "Cay Nhiều",
                                "spicy.png",
                                "Mức độ cay cao"
                        );

                // 2. Hiển thị cùng một Flyweight tại nhiều vị trí khác nhau
                sb.append("[1] Tag Chay trên món thứ nhất:\n");
                sb.append("    ")
                        .append(vegetarianTag.drawTag(10))
                        .append("\n\n");

                sb.append("[2] Cùng Tag Chay trên món khác:\n");
                sb.append("    ")
                        .append(vegetarianTag.drawTag(50))
                        .append("\n\n");

                sb.append("[3] Tag Có Đậu Phộng:\n");
                sb.append("    ")
                        .append(peanutTag.drawTag(80))
                        .append("\n\n");

                sb.append("[4] Tag Cay Nhiều:\n");
                sb.append("    ")
                        .append(spicyTag.drawTag(120))
                        .append("\n\n");

                // 3. Yêu cầu lại Tag "Chay"
                IngredientTag vegetarianTag2 =
                        TagFactory.getTag(
                                "Chay",
                                "vegetarian.png",
                                "Phù hợp món chay"
                        );

                // 4. Chứng minh Factory trả về object cũ
                boolean reused =
                        vegetarianTag == vegetarianTag2;

                sb.append("[5] Hai lần lấy Tag Chay có cùng object: ")
                        .append(reused)
                        .append("\n");

                IngredientTag tracePeanutTag = TagFactory.getTag(
                        "Có Đậu Phộng", "peanut.png", "Có thể có vết đậu phộng");
                sb.append("[6] Số nhãn đang dùng chung: ")
                        .append(TagFactory.getTotalTags())
                        .append("\n");
                boolean differentWarningPreserved = tracePeanutTag != peanutTag
                        && tracePeanutTag.getWarningMessage().equals("Có thể có vết đậu phộng");
                sb.append("[7] Hai tag trùng tên nhưng khác cảnh báo được lưu riêng · ")
                        .append(differentWarningPreserved ? "Có" : "Không")
                        .append("\n\n");

                sb.append("==> Đánh giá: ")
                        .append(reused && differentWarningPreserved ? "Đạt" : "Không đạt")
                        .append(" - Flyweight Pattern tái sử dụng các IngredientTag ")
                        .append("có cùng Intrinsic State; vị trí hiển thị được truyền ")
                        .append("từ bên ngoài dưới dạng Extrinsic State, giúp giảm ")
                        .append("số lượng object và tiết kiệm bộ nhớ.");

                break;
            }

            case "Facade":
            {
                sb.append("=== FACADE PATTERN ===\n");

                // Client chỉ làm việc với Facade
                OrderFacade orderFacade = new OrderFacade();

                String cartId = "CART-001";
                String userId = "USER-001";

                sb.append("[1] Giỏ hàng: ")
                        .append(cartId)
                        .append("\n");

                sb.append("[2] Khách hàng: ")
                        .append(userId)
                        .append("\n\n");

                String completed = orderFacade.quickPlaceOrder(cartId, userId);
                sb.append(completed);

                sb.append("\n[3] Thử đặt giỏ khác khi bếp đã giữ suất cuối:\n");
                String rejected = orderFacade.quickPlaceOrder("CART-002", userId);
                sb.append(rejected);

                int stockStep = completed.indexOf("[StockService]");
                int invoiceStep = completed.indexOf("[InvoiceService]");
                int smsStep = completed.indexOf("[SmsService]");
                boolean facadePassed = stockStep >= 0 && stockStep < invoiceStep && invoiceStep < smsStep
                        && rejected.contains("Không đủ nguyên liệu")
                        && !rejected.contains("[InvoiceService]") && !rejected.contains("[SmsService]");
                sb.append("\n==> Đánh giá: ")
                        .append(facadePassed ? "Đạt" : "Không đạt")
                        .append(" - Facade Pattern cung cấp ")
                        .append("một giao diện đơn giản quickPlaceOrder(), ")
                        .append("che giấu việc phối hợp giữa StockService, ")
                        .append("InvoiceService và SmsService.");

                break;
            }

            case "Adapter":
            {
                sb.append("=== ADAPTER PATTERN ===\n");

                double invoiceAmount = 155000.50;

                sb.append("[1] Hệ thống E-Catering yêu cầu thanh toán:\n");
                sb.append("    Số tiền: ")
                        .append(invoiceAmount)
                        .append("đ\n\n");

                // Client chỉ biết interface chuẩn OrderPayment
                OrderPayment paymentProcessor =
                        new MomoPaymentAdapter();

                sb.append("[2] Thanh toán thông qua MomoPaymentAdapter:\n");

                String payment = paymentProcessor.executePay(invoiceAmount);
                sb.append(payment);

                boolean overflowRejected = false;
                try
                {
                    paymentProcessor.executePay(Integer.MAX_VALUE + 1d);
                }
                catch (IllegalArgumentException exception)
                {
                    overflowRejected = true;
                    sb.append("[3] Thử số tiền vượt phạm vi · ")
                            .append(exception.getMessage()).append("\n");
                }

                sb.append("\n==> Đánh giá: ")
                        .append(payment.contains("[MoMo SDK]") && payment.contains("155001đ") && overflowRejected
                                ? "Đạt" : "Không đạt")
                        .append(" - Adapter Pattern chuyển đổi ")
                        .append("giao diện executePay(double) của E-Catering ")
                        .append("sang makeDeposit(int) của MoMo SDK, giúp hai ")
                        .append("hệ thống không tương thích có thể làm việc với nhau.");

                break;
            }

            case "Proxy":
            {
                sb.append("=== PROXY PATTERN ===\n");

                int storeId = 101;
                int otherStoreId = 102;

                sb.append("[1] Tài khoản STAFF:\n");
                ReportService staffProxy = new AccessControlProxy("STAFF");
                boolean staffDenied = false;
                try
                {
                    sb.append(staffProxy.viewRevenueReport(storeId));
                }
                catch (SecurityException e)
                {
                    staffDenied = true;
                    sb.append("    -> TỪ CHỐI: ")
                            .append(e.getMessage())
                            .append("\n");
                }

                sb.append("\n[2] Tài khoản ADMIN xem báo cáo cửa hàng 102:\n");
                ReportService adminProxy = new AccessControlProxy("ADMIN");
                String adminReport = adminProxy.viewRevenueReport(otherStoreId);
                sb.append(adminReport);

                sb.append("\n[3] Chủ cửa hàng 101 xem báo cáo cửa hàng mình:\n");
                ReportService ownerProxy = new AccessControlProxy("STORE_OWNER", storeId);
                String ownerReport = ownerProxy.viewRevenueReport(storeId);
                sb.append(ownerReport);

                sb.append("\n[4] Chủ cửa hàng 101 thử xem cửa hàng 102:\n");
                boolean otherStoreDenied = false;
                try
                {
                    sb.append(ownerProxy.viewRevenueReport(otherStoreId));
                }
                catch (SecurityException e)
                {
                    otherStoreDenied = true;
                    sb.append("    -> TỪ CHỐI: ")
                            .append(e.getMessage())
                            .append("\n");
                }

                boolean proxyPassed = staffDenied && otherStoreDenied
                        && adminReport.contains("[RealReportService]")
                        && ownerReport.contains("[RealReportService]")
                        && !adminReport.equals(ownerReport);
                sb.append("\n==> Đánh giá: ")
                        .append(proxyPassed ? "Đạt" : "Không đạt")
                        .append(" - Protection Proxy kiểm tra ")
                        .append("quyền truy cập trước khi chuyển tiếp yêu cầu ")
                        .append("đến RealReportService. ADMIN xem được các cửa hàng, ")
                        .append("STORE_OWNER chỉ xem được dữ liệu của cửa hàng mình.");

                break;
            }

            case "Template Method":
            {
                OrderProcessTemplate inStore = new InStoreOrderProcessor();
                OrderProcessTemplate delivery = new DeliveryOrderProcessor();
                String dineInFlow = inStore.processOrder();
                String deliveryFlow = delivery.processOrder();
                String pendingFlow = delivery.processOrder(false);

                sb.append("[1] Đơn ăn tại chỗ:\n").append(dineInFlow).append('\n');
                sb.append("[2] Đơn giao tận nơi:\n").append(deliveryFlow).append('\n');
                sb.append("[3] Đơn chờ thanh toán:\n").append(pendingFlow);

                boolean passed = dineInFlow.contains("mang món ăn đến bàn")
                        && deliveryFlow.contains("giao đến địa chỉ")
                        && dineInFlow.contains("[Bước 5]") && deliveryFlow.contains("[Bước 5]")
                        && pendingFlow.contains("Tạm dừng xử lý đơn") && !pendingFlow.contains("[Bước 3");
                sb.append("\n==> Đánh giá: ").append(passed
                        ? "PASS — Hai loại đơn dùng chung quy trình; đơn chưa thanh toán dừng trước khi chế biến."
                        : "FAIL — Trình tự hoặc điểm dừng thanh toán sai.");
                break;
            }

            case "State":
            {
                OrderContext order = new OrderContext();
                sb.append("[1] Trạng thái ban đầu: ").append(order.getCurrentState().getStateName()).append('\n');
                sb.append(order.triggerNext());
                boolean cooking = "ĐANG NẤU".equals(order.getCurrentState().getStateName());
                sb.append(order.triggerCancel());
                boolean stillCooking = "ĐANG NẤU".equals(order.getCurrentState().getStateName());
                sb.append(order.triggerNext());
                boolean shipping = "ĐANG GIAO".equals(order.getCurrentState().getStateName());
                sb.append(order.triggerCancel());
                boolean stillShipping = "ĐANG GIAO".equals(order.getCurrentState().getStateName());
                sb.append(order.triggerNext()).append(order.triggerNext());
                boolean delivered = "ĐÃ GIAO".equals(order.getCurrentState().getStateName());

                OrderContext cancelledOrder = new OrderContext();
                sb.append("\n[2] Hủy một đơn mới:\n").append(cancelledOrder.triggerCancel());
                sb.append(cancelledOrder.triggerNext());
                boolean cancelled = "ĐÃ HỦY".equals(cancelledOrder.getCurrentState().getStateName());

                sb.append("\n==> Đánh giá: ").append(cooking && stillCooking && shipping && stillShipping
                        && delivered && cancelled
                        ? "PASS — Trạng thái quyết định hành vi; giao xong và hủy đơn đều là trạng thái kết thúc."
                        : "FAIL — Đơn đã chuyển sai trạng thái.");
                break;
            }

            case "Strategy":
            {
                double distance = 12.5;
                DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();
                sb.append("So sánh ba chiến lược trên cùng quãng đường 12,5 km:\n\n");

                calculator.setStrategy(new EconomicalShipping());
                double economicalFee = calculator.calculate(distance);
                sb.append("[1] ").append(calculator.getCurrentStrategyName()).append(": ")
                        .append(String.format("%,.0f VND%n", economicalFee));

                calculator.setStrategy(new ExpressShipping());
                double expressFee = calculator.calculate(distance);
                sb.append("[2] ").append(calculator.getCurrentStrategyName()).append(": ")
                        .append(String.format("%,.0f VND%n", expressFee));

                calculator.setStrategy(new OffPeakShipping());
                double offPeakFee = calculator.calculate(distance);
                sb.append("[3] ").append(calculator.getCurrentStrategyName()).append(": ")
                        .append(String.format("%,.0f VND%n", offPeakFee));

                sb.append("\n==> Đánh giá: ").append(economicalFee == 44_500 && expressFee == 77_500
                        && offPeakFee == 36_250
                        ? "PASS — Một bộ tính phí sử dụng được cả ba thuật toán lúc chạy."
                        : "FAIL — Có chiến lược tính phí sai.");
                break;
            }


            case "Command":
            {
                Chef chef = new Chef();
                WaiterInvoker queue = new WaiterInvoker();
                queue.addCommand(new CookDishCommand("Bít tết bò", 2, chef));
                queue.addCommand(new CookDishCommand("Pizza Hải Sản", 1, chef));
                queue.addCommand(new CookDishCommand("Mì Ý Sốt Bò Bằm", 3, chef));

                int queued = queue.getQueueSize();
                sb.append("[1] Lệnh đang chờ: ").append(queued).append("\n\n");
                String execution = queue.processCommands();
                sb.append(execution);
                sb.append("\n[2] Lệnh còn lại: ").append(queue.getQueueSize()).append('\n');

                int first = execution.indexOf("2 phần Bít tết bò");
                int second = execution.indexOf("1 phần Pizza Hải Sản");
                int third = execution.indexOf("3 phần Mì Ý Sốt Bò Bằm");
                boolean passed = queued == 3 && first >= 0 && first < second && second < third
                        && queue.getQueueSize() == 0;
                sb.append("\n==> Đánh giá: ").append(passed
                        ? "PASS — Invoker thực thi theo thứ tự hàng đợi; Chef chế biến đúng món và số phần."
                        : "FAIL — Thứ tự hoặc nội dung lệnh thực thi sai.");
                break;
            }

            case "Observer":
            {
                OrderSubject subject = new OrderSubject("ORD-999");
                OrderObserver customer = new CustomerApp("Trần Văn B");
                OrderObserver driver = new DriverApp("Nguyễn Văn A");
                OrderObserver admin = new RestaurantAdminPage();
                subject.attach(customer);
                subject.attach(driver);
                subject.attach(admin);

                String shipping = subject.setOrderStatus("Đang giao");
                subject.detach(driver);
                String delivered = subject.setOrderStatus("Đã giao");
                String duplicate = subject.setOrderStatus("Đã giao");

                sb.append("[1] Đơn bắt đầu giao:\n").append(shipping);
                sb.append("\n[2] Tài xế hủy đăng ký, đơn chuyển sang đã giao:\n").append(delivered);
                sb.append("\n[3] Lặp lại trạng thái đã giao:\n").append(duplicate);

                boolean passed = shipping.contains("Thông báo đến 3 Observer") && shipping.contains("Nguyễn Văn A")
                        && delivered.contains("Thông báo đến 2 Observer") && !delivered.contains("Nguyễn Văn A")
                        && !duplicate.contains("Thông báo đến");
                sb.append("\n==> Đánh giá: ").append(passed
                        ? "PASS — Khi đổi trạng thái, Subject tự báo cho những Observer còn đăng ký."
                        : "FAIL — Danh sách người nhận hoặc thời điểm thông báo sai.");
                break;
            }

            case "Mediator":
            {
                OrderMediatorHub mediator = new OrderMediatorHub();
                KitchenComponent kitchen = new KitchenComponent(mediator);
                DriverComponent driver = new DriverComponent(mediator);
                CustomerComponent customer = new CustomerComponent(mediator);
                mediator.setKitchen(kitchen);
                mediator.setDriver(driver);
                mediator.setCustomer(customer);

                String dishChange = customer.requestChangeDish();
                String ready = kitchen.finishCooking();
                String arrived = driver.reportArrived();
                sb.append("[1] Khách yêu cầu đổi món:\n").append(dishChange);
                sb.append("\n[2] Nhà bếp nấu xong:\n").append(ready);
                sb.append("\n[3] Tài xế đến điểm giao:\n").append(arrived);

                boolean passed = dishChange.contains("[Nhà bếp] Nhận")
                        && ready.contains("[Tài xế] Nhận") && arrived.contains("[Khách hàng] Nhận");
                sb.append("\n==> Đánh giá: ").append(passed
                        ? "PASS — Mediator chuyển từng sự kiện đến đúng bên."
                        : "FAIL — Có sự kiện được chuyển sai bên nhận.");
                break;
            }


            case "Chain of Responsibility":
            {
                OrderValidator accountCheck = new AccountCheck();
                OrderValidator stockCheck = new StockCheck();
                OrderValidator balanceCheck = new BalanceCheck();
                accountCheck.setNext(stockCheck);
                stockCheck.setNext(balanceCheck);
                sb.append("Tài khoản → Tồn kho → Số dư ví\n\n");

                OrderValidationRequest[] requests = {
                    new OrderValidationRequest("NguyenVanA", true, 3, 3, 150_000, 150_000),
                    new OrderValidationRequest("NguyenVanA", true, 3, 5, 150_000, 100_000),
                    new OrderValidationRequest("NguyenVanA", true, 3, 2, 150_000, 500_000),
                    new OrderValidationRequest("NguyenVanA", false, 3, 5, 150_000, 500_000)
                };
                String[] names = {"Đơn hợp lệ", "Ví thiếu tiền", "Kho thiếu phần", "Tài khoản bị khóa"};
                int[] checksExpected = {3, 3, 2, 1};
                boolean passed = true;
                for (int i = 0; i < requests.length; i++)
                {
                    StringBuilder log = new StringBuilder();
                    boolean accepted = accountCheck.validate(requests[i], log);
                    long checksReached = log.toString().lines().filter(line -> line.startsWith("[Mắt xích")).count();
                    passed &= accepted == (i == 0) && checksReached == checksExpected[i];
                    sb.append('[').append(i + 1).append("] ").append(names[i]).append(":\n")
                            .append(log).append(accepted ? "   Đã duyệt.\n\n" : "   Đã từ chối.\n\n");
                }

                sb.append("==> Đánh giá: ").append(passed
                        ? "PASS — Mỗi mắt xích kiểm tra dữ liệu riêng và dừng chuỗi ngay khi phát hiện lỗi."
                        : "FAIL — Kết quả duyệt hoặc vị trí dừng chuỗi sai.");
                break;
            }

            case "Memento":
            {
                CateringEventOrder order = new CateringEventOrder();
                OrderDraftStore store = new OrderDraftStore();
                order.addItem("Bít tết bò Mỹ", 1_200_000);
                order.addItem("Rượu vang đỏ", 800_000);
                String original = order.getCurrentItemsString();
                store.saveDraft(order.saveToMemento());
                sb.append("[1] Lưu bản nháp ban đầu:\n").append(original);

                order.addItem("Tôm hùm Alaska nướng phô mai", 2_500_000);
                String edited = order.getCurrentItemsString();
                sb.append("\n[2] Thêm món:\n").append(edited);

                sb.append("\n[3] Hoàn tác:\n").append(order.restoreFromMemento(store.undo(order.saveToMemento())));
                String undone = order.getCurrentItemsString();
                sb.append(undone);

                sb.append("\n[4] Làm lại:\n").append(order.restoreFromMemento(store.redo(order.saveToMemento())));
                String redone = order.getCurrentItemsString();
                sb.append(redone);

                order.restoreFromMemento(store.undo(order.saveToMemento()));
                store.saveDraft(order.saveToMemento());
                order.addItem("Súp bào ngư", 1_500_000);
                boolean redoCleared = store.redo(order.saveToMemento()) == null;
                sb.append("\n[5] Sửa theo nhánh mới:\n").append(order.getCurrentItemsString());

                sb.append("\n==> Đánh giá: ").append(original.equals(undone) && edited.equals(redone) && redoCleared
                        ? "PASS — Undo/Redo khôi phục đúng bản chụp; chỉnh sửa mới xóa lịch sử làm lại cũ."
                        : "FAIL — Lịch sử hoặc dữ liệu bản chụp bị thay đổi sai.");
                break;
            }

            case "Iterator":
            {
                MenuCollection menu = new MenuCollection();
                menu.addDish("Bít tết bò", 250_000);
                menu.addDish("Mì Ý", 150_000);
                menu.addDish("Pizza Hải Sản", 180_000);
                menu.addDish("Nước Ép Chanh Dây", 45_000);

                MenuIterator iterator = menu.createIterator();
                MenuIterator secondCursor = menu.createIterator();
                menu.addDish("Chè hạt sen", 40_000);
                sb.append("[1] Iterator được tạo trước khi thêm món mới:\n");
                int seen = 0;
                while (iterator.hasNext())
                {
                    sb.append("   ").append(++seen).append(". ").append(iterator.next()).append('\n');
                }

                MenuIterator refreshed = menu.createIterator();
                int refreshedCount = 0;
                while (refreshed.hasNext())
                {
                    refreshed.next();
                    refreshedCount++;
                }
                String firstOfSecond = secondCursor.next().getName();
                sb.append("\n[2] Món đầu của iterator thứ hai: ").append(firstOfSecond).append('\n');
                sb.append("[3] Iterator mới thấy ").append(refreshedCount).append(" món.\n");
                sb.append("\n==> Đánh giá: ").append(seen == 4 && refreshedCount == 5
                        && "Bít tết bò".equals(firstOfSecond)
                        ? "PASS — Mỗi iterator có con trỏ riêng và duyệt bản chụp lúc được tạo."
                        : "FAIL — Các iterator chia sẻ vị trí hoặc duyệt sai tập món.");
                break;
            }


            case "Interpreter":
            {
                String rule = "NOT (CUSTOMER_TYPE == REGULAR) "
                        + "AND (ORDER_TOTAL >= 500000 OR ITEM_COUNT >= 10)";
                PromotionRuleInterpreter interpreter = new PromotionRuleInterpreter();
                Expression expression = interpreter.parse(rule);
                var vip = new vn.edu.patterrnsdemo.behavioral.interpreter.OrderContext(750_000, "VIP MEMBER", 8);
                var regular = new vn.edu.patterrnsdemo.behavioral.interpreter.OrderContext(750_000, "REGULAR", 12);
                var largeOrder = new vn.edu.patterrnsdemo.behavioral.interpreter.OrderContext(350_000, "VIP MEMBER", 12);
                boolean vipAccepted = expression.interpret(vip);
                boolean regularAccepted = expression.interpret(regular);
                boolean quantityAccepted = expression.interpret(largeOrder);
                boolean quotedValueMatches = interpreter.interpret("CUSTOMER_TYPE == \"VIP MEMBER\"", vip);

                sb.append("[1] Quy tắc: ").append(rule).append('\n');
                sb.append("[2] Đơn thành viên 750.000đ / 8 món: ").append(vipAccepted ? "Có ưu đãi" : "Không có ưu đãi").append('\n');
                sb.append("[3] Đơn thường 750.000đ / 12 món: ").append(regularAccepted ? "Có ưu đãi" : "Không có ưu đãi").append('\n');
                sb.append("[4] Đơn thành viên 350.000đ / 12 món: ").append(quantityAccepted ? "Có ưu đãi" : "Không có ưu đãi").append('\n');
                sb.append("\n==> Đánh giá: ").append(vipAccepted && !regularAccepted && quantityAccepted && quotedValueMatches
                        ? "PASS — Một cây biểu thức dùng lại cho nhiều đơn, xử lý đúng NOT, AND, OR và giá trị trong nháy."
                        : "FAIL — Cây biểu thức đánh giá sai một tình huống.");
                break;
            }

            case "Visitor":
            {
                OrderElement[] orders = {
                    new InStoreOrder("IS-001", 1_200_000, 120_000),
                    new DeliveryOrder("DL-001", 850_000, 40_000),
                    new vn.edu.patterrnsdemo.behavioral.visitor.CateringEventOrder("CE-001", 5_000_000, 500_000)
                };
                RevenueReportVisitor revenue = new RevenueReportVisitor();
                TaxAuditVisitor tax = new TaxAuditVisitor(new java.math.BigDecimal("0.075"),
                        TaxAuditVisitor.DEFAULT_DELIVERY_RATE, TaxAuditVisitor.DEFAULT_CATERING_RATE);
                OrderReportVisitor report = new OrderReportVisitor(revenue, tax);
                for (OrderElement order : orders)
                {
                    order.accept(report);
                }

                String output = report.getFullReport();
                sb.append(output);
                boolean passed = revenue.getTotalRevenue() == 7_710_000 && revenue.getTotalOrderCount() == 3
                        && tax.getEstimatedTax() == 717_000 && tax.getAuditedOrderCount() == 3
                        && output.contains("7,5%");
                sb.append("\n\n==> Đánh giá: ").append(passed
                        ? "PASS — Cùng ba đơn tạo được báo cáo doanh thu và thuế bằng hai Visitor."
                        : "FAIL — Báo cáo áp sai số liệu hoặc thuế suất.");
                break;
            }


            default:
                sb.append("Không Tìm Thấy Mẫu Thiết Kế Theo Yêu Cầu");
        }
        return sb.toString();
    }
}
