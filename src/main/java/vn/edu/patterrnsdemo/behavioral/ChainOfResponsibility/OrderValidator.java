package vn.edu.patterrnsdemo.behavioral.ChainOfResponsibility;

public abstract class OrderValidator
{
    private OrderValidator nextValidator;

    public void setNext(OrderValidator nextValidator)
    {
        this.nextValidator = nextValidator;
    }

    protected boolean validateNext(
            OrderValidationRequest request,
            StringBuilder logBuilder)
    {
        if (nextValidator == null)
        {
            return true;
        }

        return nextValidator.validate(
                request,
                logBuilder
        );
    }

    public abstract boolean validate(
            OrderValidationRequest request,
            StringBuilder logBuilder);
}