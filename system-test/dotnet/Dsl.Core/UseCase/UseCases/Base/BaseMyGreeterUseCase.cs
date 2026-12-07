using Driver.Port;
using Dsl.Core.Shared;
using Driver.Port.Dtos.Error;

namespace Dsl.Core.UseCase.UseCases.Base;

public abstract class BaseMyGreeterUseCase<TResponse, TVerification>
    where TVerification : ResponseVerification<TResponse>
{
    protected readonly IMyGreeterDriver _driver;
    protected readonly UseCaseContext _context;

    protected BaseMyGreeterUseCase(IMyGreeterDriver driver, UseCaseContext context)
    {
        _driver = driver;
        _context = context;
    }

    public abstract Task<MyGreeterUseCaseResult<TResponse, TVerification>> Execute();
}



