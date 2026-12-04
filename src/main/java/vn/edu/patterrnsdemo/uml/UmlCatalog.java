package vn.edu.patterrnsdemo.uml;

import java.util.List;
import java.util.Map;

import static vn.edu.patterrnsdemo.uml.UmlDiagram.Kind.*;
import static vn.edu.patterrnsdemo.uml.UmlDiagram.RelationKind.*;

/** Selected classes, members and relationships from each runnable example. */
public final class UmlCatalog {
    private UmlCatalog() {}

    private static final Map<String, UmlDiagram> DIAGRAMS = Map.ofEntries(
        diagram("Singleton", List.of(
                type(CLASS, "DesignPatternTester", "+ runTest(String): String"),
                type(CLASS, "AppConfig", "- instance: AppConfig {static}", "- AppConfig()", "+ getInstance(): AppConfig {static}")),
                relation("DesignPatternTester", DEPENDENCY, "AppConfig", "getInstance()")),

        diagram("Abstract Factory", List.of(
                type(INTERFACE, "MenuFactory", "+ createFood(): Food", "+ createDrink(): Drink"),
                type(CLASS, "AsianMenuFactory", "+ createFood(): Food", "+ createDrink(): Drink"),
                type(CLASS, "WesternMenuFactory", "+ createFood(): Food", "+ createDrink(): Drink"),
                type(INTERFACE, "Food"),
                type(INTERFACE, "Drink"),
                type(CLASS, "AsianFood", "+ getName(): String"),
                type(CLASS, "AsianDrink", "+ getName(): String")),
                relation("AsianMenuFactory", IMPLEMENTS, "MenuFactory", ""),
                relation("WesternMenuFactory", IMPLEMENTS, "MenuFactory", ""),
                relation("MenuFactory", DEPENDENCY, "Food", "createFood()"),
                relation("MenuFactory", DEPENDENCY, "Drink", "createDrink()"),
                relation("AsianMenuFactory", DEPENDENCY, "AsianFood", "«create»"),
                relation("AsianMenuFactory", DEPENDENCY, "AsianDrink", "«create»"),
                relation("AsianFood", IMPLEMENTS, "Food", ""),
                relation("AsianDrink", IMPLEMENTS, "Drink", "")),

        diagram("Factory Method", List.of(
                type(ABSTRACT, "FoodCreator", "+ createMenuEntry(): String", "+ factoryMethod(): MenuItem"),
                type(CLASS, "RegularFoodCreator", "+ factoryMethod(): MenuItem"),
                type(CLASS, "SeasonalFoodCreator", "+ factoryMethod(): MenuItem"),
                type(INTERFACE, "MenuItem", "+ getName(): String"),
                type(CLASS, "BeefSteak", "+ getName(): String"),
                type(CLASS, "SummerSalad", "+ getName(): String")),
                relation("RegularFoodCreator", EXTENDS, "FoodCreator", ""),
                relation("SeasonalFoodCreator", EXTENDS, "FoodCreator", ""),
                relation("FoodCreator", DEPENDENCY, "MenuItem", "factoryMethod()"),
                relation("RegularFoodCreator", DEPENDENCY, "BeefSteak", "«create»"),
                relation("SeasonalFoodCreator", DEPENDENCY, "SummerSalad", "«create»"),
                relation("BeefSteak", IMPLEMENTS, "MenuItem", ""),
                relation("SummerSalad", IMPLEMENTS, "MenuItem", "")),

        diagram("Builder", List.of(
                type(CLASS, "DesignPatternTester", "+ runTest(String): String"),
                type(CLASS, "Order.OrderBuilder", "+ setNote(String): OrderBuilder", "+ build(): Order"),
                type(CLASS, "Order", "- Order(OrderBuilder)", "+ getItems(): List<String>")),
                relation("DesignPatternTester", DEPENDENCY, "Order.OrderBuilder", "cấu hình"),
                relation("Order.OrderBuilder", DEPENDENCY, "Order", "«create»")),

        diagram("Prototype", List.of(
                type(CLASS, "MenuPrototypeManager", "+ createClone(String): MenuItemPrototype"),
                type(INTERFACE, "MenuItemPrototype", "+ clone(): MenuItemPrototype"),
                type(CLASS, "SpecialCombo", "+ clone(): SpecialCombo", "+ addDish(String, double): void"),
                type(CLASS, "DishItem", "+ clone(): DishItem", "+ setPrice(double): void")),
                relation("MenuPrototypeManager", ASSOCIATION, "MenuItemPrototype", "prototypes"),
                relation("SpecialCombo", IMPLEMENTS, "MenuItemPrototype", ""),
                relation("SpecialCombo", ASSOCIATION, "DishItem", "dishes")),

        diagram("Adapter", List.of(
                type(INTERFACE, "OrderPayment", "+ executePay(double): String"),
                type(CLASS, "MomoPaymentAdapter", "+ executePay(double): String"),
                type(CLASS, "ThirdPartyMomoAPI", "+ makeDeposit(int): String")),
                relation("MomoPaymentAdapter", IMPLEMENTS, "OrderPayment", ""),
                relation("MomoPaymentAdapter", COMPOSITION, "ThirdPartyMomoAPI", "momoSdk")),

        diagram("Bridge", List.of(
                type(ABSTRACT, "MenuAbstraction", "# platform: DisplayPlatform", "+ display(): String"),
                type(CLASS, "MeatMenu", "+ display(): String"),
                type(CLASS, "VegetarianMenu", "+ display(): String"),
                type(INTERFACE, "DisplayPlatform", "+ renderUI(String, List<String>): String"),
                type(CLASS, "MobileAppView", "+ renderUI(): String"),
                type(CLASS, "SmartTVView", "+ renderUI(): String"),
                type(CLASS, "WebsiteView", "+ renderUI(): String")),
                relation("MeatMenu", EXTENDS, "MenuAbstraction", ""),
                relation("VegetarianMenu", EXTENDS, "MenuAbstraction", ""),
                relation("MenuAbstraction", ASSOCIATION, "DisplayPlatform", "platform"),
                relation("MobileAppView", IMPLEMENTS, "DisplayPlatform", ""),
                relation("SmartTVView", IMPLEMENTS, "DisplayPlatform", ""),
                relation("WebsiteView", IMPLEMENTS, "DisplayPlatform", "")),

        diagram("Composite", List.of(
                type(INTERFACE, "MenuComponent", "+ getName(): String", "+ getPrice(): double"),
                type(CLASS, "ComboItem", "+ add(MenuComponent): void", "+ getPrice(): double"),
                type(CLASS, "SingleItem", "+ getPrice(): double")),
                relation("SingleItem", IMPLEMENTS, "MenuComponent", ""),
                relation("ComboItem", IMPLEMENTS, "MenuComponent", ""),
                relation("ComboItem", AGGREGATION, "MenuComponent", "children")),

        diagram("Decorator", List.of(
                type(INTERFACE, "MenuComponent", "+ getName(): String", "+ getPrice(): double"),
                type(CLASS, "BasicItem", "+ getName(): String", "+ getPrice(): double"),
                type(ABSTRACT, "ToppingDecorator", "# baseComponent: MenuComponent", "+ getPrice(): double"),
                type(CLASS, "ExtraCheese", "+ getPrice(): double"),
                type(CLASS, "ExtraEgg", "+ getPrice(): double")),
                relation("BasicItem", IMPLEMENTS, "MenuComponent", ""),
                relation("ToppingDecorator", IMPLEMENTS, "MenuComponent", ""),
                relation("ToppingDecorator", ASSOCIATION, "MenuComponent", "baseComponent"),
                relation("ExtraCheese", EXTENDS, "ToppingDecorator", ""),
                relation("ExtraEgg", EXTENDS, "ToppingDecorator", "")),

        diagram("Facade", List.of(
                type(CLASS, "OrderFacade", "+ quickPlaceOrder(String, String): String"),
                type(CLASS, "StockService", "+ deductStock(String): String"),
                type(CLASS, "InvoiceService", "+ generateInvoice(String): String"),
                type(CLASS, "SmsService", "+ sendNotification(String): String")),
                relation("OrderFacade", COMPOSITION, "StockService", "stockService"),
                relation("OrderFacade", COMPOSITION, "InvoiceService", "invoiceService"),
                relation("OrderFacade", COMPOSITION, "SmsService", "smsService")),

        diagram("Flyweight", List.of(
                type(CLASS, "DesignPatternTester", "+ runTest(String): String"),
                type(CLASS, "TagFactory", "+ getTag(String, String, String): IngredientTag {static}", "+ getTotalTags(): int {static}"),
                type(CLASS, "IngredientTag", "- tagName: String", "- warningMessage: String", "+ drawTag(int): String")),
                relation("DesignPatternTester", DEPENDENCY, "TagFactory", "getTag()"),
                relation("TagFactory", ASSOCIATION, "IngredientTag", "CACHE"),
                relation("DesignPatternTester", DEPENDENCY, "IngredientTag", "drawTag(position)")),

        diagram("Proxy", List.of(
                type(INTERFACE, "ReportService", "+ viewRevenueReport(int): String"),
                type(CLASS, "AccessControlProxy", "- hasPermission(int): boolean", "+ viewRevenueReport(int): String"),
                type(CLASS, "RealReportService", "+ viewRevenueReport(int): String")),
                relation("AccessControlProxy", IMPLEMENTS, "ReportService", ""),
                relation("RealReportService", IMPLEMENTS, "ReportService", ""),
                relation("AccessControlProxy", COMPOSITION, "RealReportService", "realService")),

        diagram("Chain of Responsibility", List.of(
                type(ABSTRACT, "OrderValidator", "- nextValidator: OrderValidator", "+ setNext(OrderValidator): void", "+ validate(OrderValidationRequest, StringBuilder): boolean"),
                type(CLASS, "OrderValidationRequest", "+ requestedPortions(): int", "+ walletBalance(): long"),
                type(CLASS, "AccountCheck", "+ validate(OrderValidationRequest, StringBuilder): boolean"),
                type(CLASS, "StockCheck", "+ validate(OrderValidationRequest, StringBuilder): boolean"),
                type(CLASS, "BalanceCheck", "+ validate(OrderValidationRequest, StringBuilder): boolean")),
                relation("OrderValidator", DEPENDENCY, "OrderValidationRequest", "validate()"),
                relation("AccountCheck", EXTENDS, "OrderValidator", ""),
                relation("StockCheck", EXTENDS, "OrderValidator", ""),
                relation("BalanceCheck", EXTENDS, "OrderValidator", "")),

        diagram("Command", List.of(
                type(CLASS, "WaiterInvoker", "+ addCommand(KitchenCommand): void", "+ processCommands(): String"),
                type(INTERFACE, "KitchenCommand", "+ execute(): String"),
                type(CLASS, "CookDishCommand", "- quantity: int", "+ execute(): String"),
                type(CLASS, "Chef", "+ cookDish(String, int): String")),
                relation("WaiterInvoker", AGGREGATION, "KitchenCommand", "commandQueue"),
                relation("CookDishCommand", IMPLEMENTS, "KitchenCommand", ""),
                relation("CookDishCommand", ASSOCIATION, "Chef", "chefReceiver")),

        diagram("Interpreter", List.of(
                type(CLASS, "PromotionRuleInterpreter", "+ parse(String): Expression"),
                type(INTERFACE, "Expression", "+ interpret(OrderContext): boolean"),
                type(CLASS, "OrderTotalExpression", "+ interpret(OrderContext): boolean"),
                type(CLASS, "AndExpression", "- left: Expression", "- right: Expression"),
                type(CLASS, "OrderContext", "+ getOrderTotal(): long", "+ getCustomerType(): String")),
                relation("PromotionRuleInterpreter", DEPENDENCY, "Expression", "parse()"),
                relation("OrderTotalExpression", IMPLEMENTS, "Expression", ""),
                relation("AndExpression", IMPLEMENTS, "Expression", ""),
                relation("AndExpression", AGGREGATION, "Expression", "left, right"),
                relation("Expression", DEPENDENCY, "OrderContext", "interpret()")),

        diagram("Iterator", List.of(
                type(CLASS, "MenuCollection", "+ createIterator(): MenuIterator"),
                type(INTERFACE, "MenuIterator", "+ hasNext(): boolean", "+ next(): MenuItem"),
                type(CLASS, "ListMenuIterator", "- position: int", "+ next(): MenuItem"),
                type(CLASS, "MenuItem", "+ getName(): String", "+ getPrice(): double")),
                relation("MenuCollection", DEPENDENCY, "ListMenuIterator", "«create»"),
                relation("ListMenuIterator", IMPLEMENTS, "MenuIterator", ""),
                relation("MenuCollection", ASSOCIATION, "MenuItem", "menuItems"),
                relation("ListMenuIterator", ASSOCIATION, "MenuItem", "items")),

        diagram("Mediator", List.of(
                type(INTERFACE, "OrderMediator", "+ notify(Event, String): String"),
                type(CLASS, "OrderMediatorHub", "+ notify(Event, String): String"),
                type(CLASS, "CustomerComponent", "+ requestChangeDish(): String"),
                type(CLASS, "KitchenComponent", "+ finishCooking(): String"),
                type(CLASS, "DriverComponent", "+ reportArrived(): String")),
                relation("OrderMediatorHub", IMPLEMENTS, "OrderMediator", ""),
                relation("CustomerComponent", ASSOCIATION, "OrderMediator", "mediator"),
                relation("KitchenComponent", ASSOCIATION, "OrderMediator", "mediator"),
                relation("DriverComponent", ASSOCIATION, "OrderMediator", "mediator"),
                relation("OrderMediatorHub", ASSOCIATION, "CustomerComponent", "customer"),
                relation("OrderMediatorHub", ASSOCIATION, "KitchenComponent", "kitchen"),
                relation("OrderMediatorHub", ASSOCIATION, "DriverComponent", "driver")),

        diagram("Memento", List.of(
                type(CLASS, "CateringEventOrder", "+ saveToMemento(): OrderMemento", "+ restoreFromMemento(OrderMemento): String"),
                type(CLASS, "OrderMemento", "~ getStateSnapshot(): List<MenuItem>", "+ getTimestamp(): Long"),
                type(CLASS, "OrderDraftStore", "+ undo(OrderMemento): OrderMemento", "+ redo(OrderMemento): OrderMemento"),
                type(CLASS, "MenuItem", "+ copy(): MenuItem")),
                relation("CateringEventOrder", DEPENDENCY, "OrderMemento", "tạo và khôi phục"),
                relation("OrderDraftStore", AGGREGATION, "OrderMemento", "lịch sử"),
                relation("OrderMemento", COMPOSITION, "MenuItem", "stateSnapshot")),

        diagram("Observer", List.of(
                type(CLASS, "OrderSubject", "+ attach(OrderObserver): void", "+ detach(OrderObserver): void", "+ setOrderStatus(String): String"),
                type(INTERFACE, "OrderObserver", "+ update(String): String"),
                type(CLASS, "CustomerApp", "+ update(String): String"),
                type(CLASS, "DriverApp", "+ update(String): String"),
                type(CLASS, "RestaurantAdminPage", "+ update(String): String")),
                relation("OrderSubject", ASSOCIATION, "OrderObserver", "observers"),
                relation("CustomerApp", IMPLEMENTS, "OrderObserver", ""),
                relation("DriverApp", IMPLEMENTS, "OrderObserver", ""),
                relation("RestaurantAdminPage", IMPLEMENTS, "OrderObserver", "")),

        diagram("State", List.of(
                type(CLASS, "OrderContext", "+ triggerNext(): String", "+ triggerCancel(): String"),
                type(INTERFACE, "OrderState", "+ handleNext(OrderContext): String", "+ handleCancel(OrderContext): String"),
                type(CLASS, "NewState", "+ getStateName(): String"),
                type(CLASS, "CookingState", "+ getStateName(): String"),
                type(CLASS, "ShippingState", "+ getStateName(): String"),
                type(CLASS, "DeliveredState", "+ getStateName(): String"),
                type(CLASS, "CancelledState", "+ getStateName(): String")),
                relation("OrderContext", ASSOCIATION, "OrderState", "currentState"),
                relation("NewState", IMPLEMENTS, "OrderState", ""),
                relation("CookingState", IMPLEMENTS, "OrderState", ""),
                relation("ShippingState", IMPLEMENTS, "OrderState", ""),
                relation("DeliveredState", IMPLEMENTS, "OrderState", ""),
                relation("CancelledState", IMPLEMENTS, "OrderState", "")),

        diagram("Strategy", List.of(
                type(CLASS, "DeliveryFeeCalculator", "+ setStrategy(ShippingStrategy): void", "+ calculate(double): double"),
                type(INTERFACE, "ShippingStrategy", "+ calculateFee(double): double"),
                type(CLASS, "EconomicalShipping", "+ calculateFee(double): double"),
                type(CLASS, "ExpressShipping", "+ calculateFee(double): double"),
                type(CLASS, "OffPeakShipping", "+ calculateFee(double): double")),
                relation("DeliveryFeeCalculator", ASSOCIATION, "ShippingStrategy", "currentStrategy"),
                relation("EconomicalShipping", IMPLEMENTS, "ShippingStrategy", ""),
                relation("ExpressShipping", IMPLEMENTS, "ShippingStrategy", ""),
                relation("OffPeakShipping", IMPLEMENTS, "ShippingStrategy", "")),

        diagram("Template Method", List.of(
                type(ABSTRACT, "OrderProcessTemplate", "+ processOrder(boolean): String {final}", "# cook(): String", "# deliver(): String"),
                type(CLASS, "DeliveryOrderProcessor", "# cook(): String", "# deliver(): String"),
                type(CLASS, "InStoreOrderProcessor", "# cook(): String", "# deliver(): String")),
                relation("DeliveryOrderProcessor", EXTENDS, "OrderProcessTemplate", ""),
                relation("InStoreOrderProcessor", EXTENDS, "OrderProcessTemplate", "")),

        diagram("Visitor", List.of(
                type(INTERFACE, "OrderElement", "+ accept(OrderVisitor): void"),
                type(INTERFACE, "OrderVisitor", "+ visit(InStoreOrder): void", "+ visit(DeliveryOrder): void", "+ visit(CateringEventOrder): void"),
                type(CLASS, "InStoreOrder", "+ accept(OrderVisitor): void"),
                type(CLASS, "DeliveryOrder", "+ accept(OrderVisitor): void"),
                type(CLASS, "CateringEventOrder", "+ accept(OrderVisitor): void"),
                type(CLASS, "RevenueReportVisitor", "+ getTotalRevenue(): long"),
                type(CLASS, "TaxAuditVisitor", "+ getEstimatedTax(): long")),
                relation("OrderElement", DEPENDENCY, "OrderVisitor", "accept()"),
                relation("InStoreOrder", IMPLEMENTS, "OrderElement", ""),
                relation("DeliveryOrder", IMPLEMENTS, "OrderElement", ""),
                relation("CateringEventOrder", IMPLEMENTS, "OrderElement", ""),
                relation("RevenueReportVisitor", IMPLEMENTS, "OrderVisitor", ""),
                relation("TaxAuditVisitor", IMPLEMENTS, "OrderVisitor", ""))
    );

    public static UmlDiagram forPattern(String name) {
        return name == null ? null : DIAGRAMS.get(name);
    }

    private static Map.Entry<String, UmlDiagram> diagram(String name, List<UmlDiagram.Type> types,
                                                          UmlDiagram.Relation... relations) {
        return Map.entry(name, new UmlDiagram(name, types, List.of(relations)));
    }

    private static UmlDiagram.Type type(UmlDiagram.Kind kind, String name, String... members) {
        return new UmlDiagram.Type(name, kind, List.of(members));
    }

    private static UmlDiagram.Relation relation(String from, UmlDiagram.RelationKind kind,
                                                String to, String label) {
        return new UmlDiagram.Relation(from, to, kind, label);
    }
}
