using System.Runtime.CompilerServices;
using Dsl.Port.Then.Steps;
using Dsl.Core.Shared;

namespace Dsl.Core.Scenario.Then;

/// <summary>
/// Deferred success assertion builder - allows chaining .And().Greeting().HasMessage(...) before awaiting.
/// </summary>
public class ThenSuccess<TSuccessResponse, TSuccessVerification> : IThenSuccess
    where TSuccessVerification : ResponseVerification<TSuccessResponse>
{
    private readonly ThenStage<TSuccessResponse, TSuccessVerification> _thenClause;

    internal ThenSuccess(ThenStage<TSuccessResponse, TSuccessVerification> thenClause)
    {
        _thenClause = thenClause;
    }

    public ThenSuccessAnd<TSuccessResponse, TSuccessVerification> And()
    {
        return new ThenSuccessAnd<TSuccessResponse, TSuccessVerification>(_thenClause);
    }

    IThenSuccessAnd IThenSuccess.And() => And();

    public TaskAwaiter GetAwaiter() => VerifySuccess().GetAwaiter();

    private async Task VerifySuccess()
    {
        var result = await _thenClause.GetExecutionResult();
        _ = result.Result.ShouldSucceed();
    }
}
