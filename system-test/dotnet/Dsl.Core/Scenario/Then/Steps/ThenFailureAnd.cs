using Dsl.Port.Then.Steps;
using Dsl.Core.Shared;
using Dsl.Core.UseCase.UseCases.Base;

namespace Dsl.Core.Scenario.Then;

public class ThenFailureAnd<TSuccessResponse, TSuccessVerification> : IThenFailureAnd
    where TSuccessVerification : ResponseVerification<TSuccessResponse>
{
    private readonly ThenStage<TSuccessResponse, TSuccessVerification> _thenClause;
    private readonly List<Action<SystemErrorFailureVerification>> _failureAssertions;

    internal ThenFailureAnd(
        ThenStage<TSuccessResponse, TSuccessVerification> thenClause,
        List<Action<SystemErrorFailureVerification>> failureAssertions)
    {
        _thenClause = thenClause;
        _failureAssertions = failureAssertions;
    }

    public IThenUser User(string userId)
    {
        return new Steps.ThenUser(_thenClause.App, userId, VerifyFailure);
    }

    public IThenJsonPlaceholder JsonPlaceholder()
    {
        return new Steps.ThenJsonPlaceholder(_thenClause.App, VerifyFailure);
    }

    private async Task VerifyFailure()
    {
        var result = await _thenClause.GetExecutionResult();
        if (result.Result == null)
            throw new InvalidOperationException("Cannot verify failure: no operation was executed");
        var failureVerification = result.Result.ShouldFail();
        foreach (var assertion in _failureAssertions)
        {
            assertion(failureVerification);
        }
    }
}
