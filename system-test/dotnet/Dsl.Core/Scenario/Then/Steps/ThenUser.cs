using Dsl.Core.External.JsonPlaceholder.UseCases;
using Dsl.Port.Then.Steps;

namespace Dsl.Core.Scenario.Then.Steps;

public class ThenUser : BaseThenLookup, IThenUser
{
    private readonly string _userId;
    private GetUserVerification? _verification;

    public ThenUser(UseCaseDsl app, string userId, Func<Task> prelude)
        : base(app, prelude)
    {
        _userId = userId;
        // Fetches the user from JSONPlaceholder first; the assertions then read what came back.
        AddVerification(async () =>
        {
            _verification = (await _app.JsonPlaceholder().GetUser().UserId(_userId).Execute()).ShouldSucceed();
        });
    }

    public IThenUser HasUserId(string expectedUserId)
    {
        AddVerification(() =>
        {
            _verification!.UserId(expectedUserId);
            return Task.CompletedTask;
        });
        return this;
    }

    public IThenUser HasName(string expectedName)
    {
        AddVerification(() =>
        {
            _verification!.Name(expectedName);
            return Task.CompletedTask;
        });
        return this;
    }

    public IThenUser User(string userId) => new ThenUser(_app, userId, Execute);

    public IThenJsonPlaceholder JsonPlaceholder() => new ThenJsonPlaceholder(_app, Execute);
}
