using Driver.Port;
using Dsl.Core.UseCase.UseCases.Base;
using Driver.Port.Dtos;
using Driver.Port.Dtos.Error;
using Common;
using Dsl.Core.Shared;

namespace Dsl.Core.UseCase.UseCases;

public class GoToMyGreeter : BaseMyGreeterUseCase<VoidValue, VoidVerification>
{
    public GoToMyGreeter(IMyGreeterDriver driver, UseCaseContext context)
        : base(driver, context)
    {
    }

    public override async Task<MyGreeterUseCaseResult<VoidValue, VoidVerification>> Execute()
    {
        var result = await _driver.GoToMyGreeterAsync(new GoToMyGreeterRequest()).MapVoidAsync();

        return new MyGreeterUseCaseResult<VoidValue, VoidVerification>(
            result,
            _context,
            (response, ctx) => new VoidVerification(response, ctx));
    }
}



