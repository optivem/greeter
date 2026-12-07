using Dsl.Core.External.JsonPlaceholder.UseCases.Base;
using Driver.Port.External.JsonPlaceholder;
using Driver.Port.External.JsonPlaceholder.Dtos;
using Dsl.Core.Shared;

namespace Dsl.Core.External.JsonPlaceholder.UseCases;

public class GetUser : BaseJsonPlaceholderUseCase<GetUserResponse, GetUserVerification>
{
    private string? _userId;

    public GetUser(IJsonPlaceholderDriver driver, UseCaseContext context)
        : base(driver, context)
    {
    }

    public GetUser UserId(string? userId)
    {
        _userId = userId;
        return this;
    }

    public override async Task<JsonPlaceholderUseCaseResult<GetUserResponse, GetUserVerification>> Execute()
    {
        var result = await _driver.GetUserAsync(new GetUserRequest { UserId = _userId });

        return new JsonPlaceholderUseCaseResult<GetUserResponse, GetUserVerification>(
            result,
            _context,
            (response, ctx) => new GetUserVerification(response, ctx));
    }
}
