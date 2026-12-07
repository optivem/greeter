using Driver.Port;
using Dsl.Core.UseCase.UseCases.Base;
using Driver.Port.Dtos;
using Dsl.Core.Shared;

namespace Dsl.Core.UseCase.UseCases;

public class Greet : BaseMyGreeterUseCase<GreetResponse, GreetVerification>
{
    private string? _userId;

    public Greet(IMyGreeterDriver driver, UseCaseContext context)
        : base(driver, context)
    {
    }

    public Greet UserId(string? userId)
    {
        _userId = userId;
        return this;
    }

    public override async Task<MyGreeterUseCaseResult<GreetResponse, GreetVerification>> Execute()
    {
        var request = new GreetRequest
        {
            UserId = _userId
        };

        var result = await _driver.GreetAsync(request);

        return new MyGreeterUseCaseResult<GreetResponse, GreetVerification>(
            result,
            _context,
            (response, ctx) => new GreetVerification(response, ctx));
    }
}
