using Dsl.Port.Given.Steps;
using Dsl.Port.Then;
using Dsl.Port.When;

namespace Dsl.Port.Given;

public interface IGivenStage
{
    IGivenErp Erp();

    IGivenProduct Product();

    IGivenProducts Products();

    IGivenOrder Order();

    IGivenClock Clock();

    IGivenCountry Country();

    IGivenPromotion Promotion();

    IGivenCoupon Coupon();

    IGivenProfile Profile();

    IWhenStage When();

    IThenStage Then();
}
