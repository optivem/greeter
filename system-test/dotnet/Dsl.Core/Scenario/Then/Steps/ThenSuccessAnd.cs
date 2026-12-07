using Dsl.Port.Then.Steps;
using Dsl.Core.Shared;

namespace Dsl.Core.Scenario.Then;

public class ThenSuccessAnd<TSuccessResponse, TSuccessVerification> : IThenSuccessAnd
    where TSuccessVerification : ResponseVerification<TSuccessResponse>
{
    private readonly ThenStage<TSuccessResponse, TSuccessVerification> _thenClause;

    internal ThenSuccessAnd(ThenStage<TSuccessResponse, TSuccessVerification> thenClause)
    {
        _thenClause = thenClause;
    }

    public ThenGreeting<TSuccessResponse, TSuccessVerification> Greeting()
    {
        return new ThenGreeting<TSuccessResponse, TSuccessVerification>(_thenClause);
    }

    IThenGreeting IThenSuccessAnd.Greeting() => Greeting();

    public IThenUser User(string userId)
    {
        return new Steps.ThenUser(_thenClause.App, userId, VerifySuccess);
    }

    public IThenJsonPlaceholder JsonPlaceholder()
    {
        return new Steps.ThenJsonPlaceholder(_thenClause.App, VerifySuccess);
    }

    private async Task VerifySuccess()
    {
        var result = await _thenClause.GetExecutionResult();
        _ = result.Result.ShouldSucceed();
    }
}
