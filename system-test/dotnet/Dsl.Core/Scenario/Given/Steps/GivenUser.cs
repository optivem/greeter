using Dsl.Port.Given.Steps;
using Driver.Adapter;
using static Dsl.Core.Scenario.ScenarioDefaults;

namespace Dsl.Core.Scenario.Given;

public class GivenUser : BaseGiven, IGivenUser
{
    private string? _userId;
    private string? _name;
    private bool _doesNotExist;

    public GivenUser(GivenStage givenClause) : base(givenClause)
    {
        WithId(DefaultUserId);
        WithName(DefaultUserName);
    }

    public GivenUser WithId(string userId)
    {
        _userId = userId;
        return this;
    }

    IGivenUser IGivenUser.WithId(string userId) => WithId(userId);

    public GivenUser WithName(string name)
    {
        _name = name;
        return this;
    }

    IGivenUser IGivenUser.WithName(string name) => WithName(name);

    public GivenUser ThatDoesNotExist()
    {
        _doesNotExist = true;
        return this;
    }

    IGivenUser IGivenUser.ThatDoesNotExist() => ThatDoesNotExist();

    internal override async Task Execute(UseCaseDsl app)
    {
        if (_doesNotExist)
        {
            (await app.JsonPlaceholder().ReturnsUserNotFound()
                .UserId(_userId)
                .Execute())
                .ShouldSucceed();
            return;
        }

        (await app.JsonPlaceholder().ReturnsUser()
            .UserId(_userId)
            .Name(_name)
            .Execute())
            .ShouldSucceed();
    }
}
