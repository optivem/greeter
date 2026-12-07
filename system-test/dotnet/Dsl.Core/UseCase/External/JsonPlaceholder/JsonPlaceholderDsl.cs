using Dsl.Core.External.JsonPlaceholder.UseCases;
using Driver.Port.External.JsonPlaceholder;
using Dsl.Core.Shared;

namespace Dsl.Core.External.JsonPlaceholder;

public class JsonPlaceholderDsl : IDisposable, IAsyncDisposable
{
    private readonly IJsonPlaceholderDriver _driver;
    private readonly UseCaseContext _context;
    private bool _disposed;

    public JsonPlaceholderDsl(IJsonPlaceholderDriver driver, UseCaseContext context)
    {
        _driver = driver;
        _context = context;
    }

    public void Dispose()
    {
        Dispose(true);
        GC.SuppressFinalize(this);
    }

    public async ValueTask DisposeAsync()
    {
        await _driver.DisposeAsync();
        _disposed = true;
        GC.SuppressFinalize(this);
    }

    protected virtual void Dispose(bool disposing)
    {
        if (_disposed) return;
        if (disposing)
            _driver?.Dispose();
        _disposed = true;
    }

    public GoToJsonPlaceholder GoToJsonPlaceholder() => new(_driver, _context);

    public ReturnsUser ReturnsUser() => new(_driver, _context);

    public GetUser GetUser() => new(_driver, _context);

    public ReturnsUserNotFound ReturnsUserNotFound() => new(_driver, _context);

    public ReturnsUnavailable ReturnsUnavailable() => new(_driver, _context);

    public ReturnsSlow ReturnsSlow() => new(_driver, _context);
}
