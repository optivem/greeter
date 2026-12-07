using Dsl.Port.Then.Steps;
using static Dsl.Core.Scenario.ScenarioDefaults;

namespace Dsl.Core.Scenario.Then.Steps;

public class ThenJsonPlaceholder : BaseThenLookup, IThenJsonPlaceholder
{
    public ThenJsonPlaceholder(UseCaseDsl app, Func<Task> prelude)
        : base(app, prelude)
    {
    }

    public IThenJsonPlaceholder IsUnavailable()
    {
        AddVerification(async () =>
        {
            (await _app.JsonPlaceholder().GetUser().UserId(DefaultUserId).Execute()).ShouldFail();
        });
        return this;
    }

    public IThenJsonPlaceholder HasNoUser(string userId)
    {
        AddVerification(async () =>
        {
            (await _app.JsonPlaceholder().GetUser().UserId(userId).Execute()).ShouldFail();
        });
        return this;
    }

    public IThenUser User(string userId) => new ThenUser(_app, userId, Execute);
}
