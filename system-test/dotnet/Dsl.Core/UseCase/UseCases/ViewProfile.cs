using Driver.Port;
using Dsl.Core.UseCase.UseCases.Base;
using Dsl.Core.Shared;
using Driver.Port.Dtos;

namespace Dsl.Core.UseCase.UseCases;

public class ViewProfile : BaseMyGreeterUseCase<ViewProfileResponse, ViewProfileVerification>
{
    public ViewProfile(IMyGreeterDriver driver, UseCaseContext context)
        : base(driver, context)
    {
    }

    public override async Task<MyGreeterUseCaseResult<ViewProfileResponse, ViewProfileVerification>> Execute()
    {
        var result = await _driver.ViewProfileAsync(new ViewProfileRequest());

        return new MyGreeterUseCaseResult<ViewProfileResponse, ViewProfileVerification>(
            result,
            _context,
            (response, ctx) => new ViewProfileVerification(response, ctx));
    }
}
