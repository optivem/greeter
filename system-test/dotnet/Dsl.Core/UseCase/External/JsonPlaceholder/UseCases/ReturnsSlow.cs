using Dsl.Core.External.JsonPlaceholder.UseCases.Base;
using Driver.Port.External.JsonPlaceholder;
using Common;
using Dsl.Core.Shared;

namespace Dsl.Core.External.JsonPlaceholder.UseCases;

public class ReturnsSlow : BaseJsonPlaceholderUseCase<VoidValue, VoidVerification>
{
    public ReturnsSlow(IJsonPlaceholderDriver driver, UseCaseContext context)
        : base(driver, context)
    {
    }

    public override async Task<JsonPlaceholderUseCaseResult<VoidValue, VoidVerification>> Execute()
    {
        var result = await _driver.ReturnsSlowAsync();

        return new JsonPlaceholderUseCaseResult<VoidValue, VoidVerification>(
            result,
            _context,
            (response, ctx) => new VoidVerification(response, ctx));
    }
}
