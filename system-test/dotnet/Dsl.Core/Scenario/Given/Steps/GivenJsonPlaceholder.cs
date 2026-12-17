using Dsl.Port.Given.Steps;
using Driver.Adapter;

namespace Dsl.Core.Scenario.Given;

/// <summary>
/// JSONPlaceholder's availability fails every call when it is unavailable, whatever users are staged.
/// </summary>
public class GivenJsonPlaceholder : BaseGiven, IGivenJsonPlaceholder
{
    private bool _unavailable;

    public GivenJsonPlaceholder(GivenStage givenClause) : base(givenClause)
    {
    }

    public GivenJsonPlaceholder Unavailable()
    {
        _unavailable = true;
        return this;
    }

    IGivenJsonPlaceholder IGivenJsonPlaceholder.Unavailable() => Unavailable();

    internal override async Task Execute(UseCaseDsl app)
    {
        if (_unavailable)
        {
            (await app.JsonPlaceholder().ReturnsUnavailable().Execute()).ShouldSucceed();
        }
    }
}
