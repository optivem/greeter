using System.Runtime.CompilerServices;
using Dsl.Core.Shared;
using Dsl.Core.UseCase.UseCases;
using Dsl.Port.Then.Steps;

namespace Dsl.Core.Scenario.Then;

/// <summary>
/// Deferred greeting assertion: on await, the executed operation must have succeeded and greeted someone.
/// Enables fluent syntax: await Scenario(...).Then().ShouldSucceed().And().Greeting().HasMessage("...");
/// </summary>
public class ThenGreeting<TSuccessResponse, TSuccessVerification> : IThenGreeting
    where TSuccessVerification : ResponseVerification<TSuccessResponse>
{
    private readonly ThenStage<TSuccessResponse, TSuccessVerification> _thenClause;
    private readonly List<Action<GreetVerification>> _assertions = [];

    internal ThenGreeting(ThenStage<TSuccessResponse, TSuccessVerification> thenClause)
    {
        _thenClause = thenClause;
    }

    public IThenGreeting HasMessage(string expectedMessage)
    {
        _assertions.Add(v => v.Message(expectedMessage));
        return this;
    }

    public IThenUser User(string userId) => new Steps.ThenUser(_thenClause.App, userId, VerifyGreeting);

    public IThenJsonPlaceholder JsonPlaceholder() => new Steps.ThenJsonPlaceholder(_thenClause.App, VerifyGreeting);

    public TaskAwaiter GetAwaiter() => VerifyGreeting().GetAwaiter();

    private async Task VerifyGreeting()
    {
        var result = await _thenClause.GetExecutionResult();
        var verification = result.Result.ShouldSucceed();
        if (verification is not GreetVerification greetVerification)
        {
            throw new InvalidOperationException("Cannot verify greeting: the executed operation did not greet anyone");
        }

        foreach (var assertion in _assertions)
        {
            assertion(greetVerification);
        }
    }
}
