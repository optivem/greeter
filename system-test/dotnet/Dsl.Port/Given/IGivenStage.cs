using Dsl.Port.Given.Steps;
using Dsl.Port.Then;
using Dsl.Port.When;

namespace Dsl.Port.Given;

public interface IGivenStage
{
    IGivenUser User();

    IGivenJsonPlaceholder JsonPlaceholder();

    IWhenStage When();

    IThenStage Then();
}
