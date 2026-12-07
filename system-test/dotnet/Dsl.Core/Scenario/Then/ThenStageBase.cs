using Dsl.Core.Scenario.Then.Steps;
using Dsl.Port.Then;
using Dsl.Port.Then.Steps;

namespace Dsl.Core.Scenario.Then;

public class ThenStageBase : IThenStage
{
    protected readonly UseCaseDsl _app;
    private readonly Func<Task>? _setup;
    private bool _setupCompleted;

    public ThenStageBase(UseCaseDsl app, Func<Task>? setup = null)
    {
        _app = app;
        _setup = setup;
        _setupCompleted = false;
    }

    public IThenJsonPlaceholder JsonPlaceholder()
    {
        return new Steps.ThenJsonPlaceholder(_app, EnsureSetup);
    }

    public IThenUser User(string userId)
    {
        return new Steps.ThenUser(_app, userId, EnsureSetup);
    }

    protected async Task EnsureSetup()
    {
        if (!_setupCompleted && _setup != null)
        {
            await _setup();
            _setupCompleted = true;
        }
    }
}
