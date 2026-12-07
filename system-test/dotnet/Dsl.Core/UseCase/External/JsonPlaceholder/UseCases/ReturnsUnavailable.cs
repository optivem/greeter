using Dsl.Core.External.JsonPlaceholder.UseCases.Base;
using Driver.Port.External.JsonPlaceholder;
using Common;
using Dsl.Core.Shared;

namespace Dsl.Core.External.JsonPlaceholder.UseCases;

public class ReturnsUnavailable : BaseJsonPlaceholderUseCase<VoidValue, VoidVerification>
{
    public ReturnsUnavailable(IJsonPlaceholderDriver driver, UseCaseContext context)
        : base(driver, context)
    {
    }

    public override async Task<JsonPlaceholderUseCaseResult<VoidValue, VoidVerification>> Execute()
    {
        var result = await _driver.ReturnsUnavailableAsync();

        return new JsonPlaceholderUseCaseResult<VoidValue, VoidVerification>(
            result,
            _context,
            (response, ctx) => new VoidVerification(response, ctx));
    }
}
