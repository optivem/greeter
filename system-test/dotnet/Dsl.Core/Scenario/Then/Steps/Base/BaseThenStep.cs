using System.Runtime.CompilerServices;

namespace Dsl.Core.Scenario.Then.Steps;

/// <summary>
/// Deferred lookup against an external system: records assertions, then on await runs the prelude (setup or the
/// verification of the step before), and runs the assertions in order.
/// Enables fluent syntax: await Scenario(...).Then().User("1").HasName("...").JsonPlaceholder().IsUnavailable();
/// </summary>
public abstract class BaseThenLookup
{
    protected readonly UseCaseDsl _app;
    private readonly Func<Task> _prelude;
    private readonly List<Func<Task>> _verifications = [];

    protected BaseThenLookup(UseCaseDsl app, Func<Task> prelude)
    {
        _app = app;
        _prelude = prelude;
    }

    protected void AddVerification(Func<Task> verification)
    {
        _verifications.Add(verification);
    }

    public TaskAwaiter GetAwaiter() => Execute().GetAwaiter();

    protected async Task Execute()
    {
        await _prelude();
        foreach (var verification in _verifications)
        {
            await verification();
        }
    }
}
