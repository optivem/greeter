using Driver.Port;
using Dsl.Core.UseCase.UseCases;
using Dsl.Core.Shared;

namespace Dsl.Core.UseCase;

public class MyGreeterDsl : IAsyncDisposable
{
    private readonly IMyGreeterDriver _driver;
    private readonly UseCaseContext _context;

    private MyGreeterDsl(IMyGreeterDriver driver, UseCaseContext context)
    {
        _driver = driver;
        _context = context;
    }

    public static Task<MyGreeterDsl> CreateAsync(IMyGreeterDriver driver, UseCaseContext context)
    {
        return Task.FromResult(new MyGreeterDsl(driver, context));
    }

    public async ValueTask DisposeAsync()
    {
        if (_driver != null)
            await _driver.DisposeAsync();
        GC.SuppressFinalize(this);
    }

    public GoToMyGreeter GoToMyGreeter() => new(_driver, _context);

    // optivem-sample:begin
    public Greet Greet() => new(_driver, _context);
    // optivem-sample:end
}
