using Dsl.Core.External.JsonPlaceholder.UseCases.Base;
using Driver.Port.External.JsonPlaceholder;
using Driver.Port.External.JsonPlaceholder.Dtos;
using Common;
using Dsl.Core.Shared;

namespace Dsl.Core.External.JsonPlaceholder.UseCases;

public class ReturnsUser : BaseJsonPlaceholderUseCase<VoidValue, VoidVerification>
{
    private string? _userId;
    private string? _name;

    public ReturnsUser(IJsonPlaceholderDriver driver, UseCaseContext context)
        : base(driver, context)
    {
    }

    public ReturnsUser UserId(string? userId)
    {
        _userId = userId;
        return this;
    }

    public ReturnsUser Name(string? name)
    {
        _name = name;
        return this;
    }

    public override async Task<JsonPlaceholderUseCaseResult<VoidValue, VoidVerification>> Execute()
    {
        var request = new ReturnsUserRequest
        {
            UserId = _userId,
            Name = _name
        };

        var result = await _driver.ReturnsUserAsync(request);

        return new JsonPlaceholderUseCaseResult<VoidValue, VoidVerification>(
            result,
            _context,
            (response, ctx) => new VoidVerification(response, ctx));
    }
}
