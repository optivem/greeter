using Dsl.Core.External.JsonPlaceholder.UseCases.Base;
using Driver.Port.External.JsonPlaceholder;
using Driver.Port.External.JsonPlaceholder.Dtos;
using Common;
using Dsl.Core.Shared;

namespace Dsl.Core.External.JsonPlaceholder.UseCases;

public class ReturnsUserNotFound : BaseJsonPlaceholderUseCase<VoidValue, VoidVerification>
{
    private string? _userId;

    public ReturnsUserNotFound(IJsonPlaceholderDriver driver, UseCaseContext context)
        : base(driver, context)
    {
    }

    public ReturnsUserNotFound UserId(string? userId)
    {
        _userId = userId;
        return this;
    }

    public override async Task<JsonPlaceholderUseCaseResult<VoidValue, VoidVerification>> Execute()
    {
        var request = new ReturnsUserNotFoundRequest
        {
            UserId = _userId
        };

        var result = await _driver.ReturnsUserNotFoundAsync(request);

        return new JsonPlaceholderUseCaseResult<VoidValue, VoidVerification>(
            result,
            _context,
            (response, ctx) => new VoidVerification(response, ctx));
    }
}
