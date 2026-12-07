using Dsl.Core.Scenario.When.Steps.Base;
using Dsl.Port;
using Dsl.Port.When.Steps;
using Driver.Port.Dtos;
using Dsl.Core.UseCase.UseCases;
using static Dsl.Core.Scenario.ScenarioDefaults;

namespace Dsl.Core.Scenario.When.Steps;

public class WhenGreet : BaseWhen<GreetResponse, GreetVerification>, IWhenGreet
{
    private string? _userId;

    public WhenGreet(UseCaseDsl app, ScenarioDsl scenario, Func<Task> ensureGiven)
        : base(app, scenario, ensureGiven)
    {
        WithUserId(DefaultUserId);
    }

    public WhenGreet WithUserId(string? userId)
    {
        _userId = userId;
        return this;
    }

    IWhenGreet IWhenGreet.WithUserId(string? userId) => WithUserId(userId);

    protected override async Task<ExecutionResult<GreetResponse, GreetVerification>> Execute(UseCaseDsl app)
    {
        var myGreeter = await app.MyGreeter(ChannelMode.Dynamic, Channel);
        var result = await myGreeter.Greet()
            .UserId(_userId)
            .Execute();

        return new ExecutionResultBuilder<GreetResponse, GreetVerification>(result)
            .UserId(_userId)
            .Build();
    }
}
