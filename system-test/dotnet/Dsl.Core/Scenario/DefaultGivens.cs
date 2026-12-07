using static Dsl.Core.Scenario.ScenarioDefaults;

namespace Dsl.Core.Scenario;

/// <summary>
/// Single owner of "which default givens are present". Values come only from ScenarioDefaults;
/// each default is created at most once per scenario.
/// </summary>
public sealed class DefaultGivens
{
    private readonly UseCaseDsl _app;
    private bool _hasUser;

    public DefaultGivens(UseCaseDsl app)
    {
        _app = app;
    }

    public void MarkUser() => _hasUser = true;

    /// <summary>Creates the missing defaults that something depends on: a When step that acts needs a user to greet.</summary>
    public async Task EnsureAsync(bool whenStepRuns)
    {
        if (whenStepRuns && !_hasUser)
        {
            (await _app.JsonPlaceholder().ReturnsUser()
                .UserId(DefaultUserId)
                .Name(DefaultUserName)
                .Execute())
                .ShouldSucceed();
            _hasUser = true;
        }
    }
}
