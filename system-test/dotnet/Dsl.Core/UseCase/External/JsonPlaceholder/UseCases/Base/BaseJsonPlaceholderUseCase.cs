using Driver.Port.External.JsonPlaceholder;
using Dsl.Core.Shared;

namespace Dsl.Core.External.JsonPlaceholder.UseCases.Base;

public abstract class BaseJsonPlaceholderUseCase<TResponse, TVerification>
    where TVerification : ResponseVerification<TResponse>
{
    protected readonly IJsonPlaceholderDriver _driver;
    protected readonly UseCaseContext _context;

    protected BaseJsonPlaceholderUseCase(IJsonPlaceholderDriver driver, UseCaseContext context)
    {
        _driver = driver;
        _context = context;
    }

    public abstract Task<JsonPlaceholderUseCaseResult<TResponse, TVerification>> Execute();
}
