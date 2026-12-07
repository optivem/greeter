using Dsl.Port.Given.Steps;
using Driver.Adapter;

namespace Dsl.Core.Scenario.Given;

/// <summary>
/// JSONPlaceholder's availability; an unavailable JSONPlaceholder fails every call, and a slow one answers every
/// call only after the system's outbound timeout, whatever users are staged.
/// </summary>
public class GivenJsonPlaceholder : BaseGiven, IGivenJsonPlaceholder
{
    private bool _unavailable;
    private bool _slow;

    public GivenJsonPlaceholder(GivenStage givenClause) : base(givenClause)
    {
    }

    public GivenJsonPlaceholder Unavailable()
    {
        _unavailable = true;
        return this;
    }

    IGivenJsonPlaceholder IGivenJsonPlaceholder.Unavailable() => Unavailable();

    public GivenJsonPlaceholder Slow()
    {
        _slow = true;
        return this;
    }

    IGivenJsonPlaceholder IGivenJsonPlaceholder.Slow() => Slow();

    internal override async Task Execute(UseCaseDsl app)
    {
        if (_slow)
        {
            (await app.JsonPlaceholder().ReturnsSlow().Execute()).ShouldSucceed();
        }

        if (_unavailable)
        {
            (await app.JsonPlaceholder().ReturnsUnavailable().Execute()).ShouldSucceed();
        }
    }
}
