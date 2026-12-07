using MyCompany.MyGreeter.Backend.Data;

namespace MyCompany.MyGreeter.Backend.Core.Services;

/// <summary>
/// Answers "is this part of the system up?" for the frontend's wake-up screen. Any failure is just "down",
/// never an exception.
/// </summary>
public class StatusService(AppDbContext dbContext)
{
    /// <summary>True when the system is up, false when down, null when the name is not a known system.</summary>
    public async Task<bool?> IsUpAsync(string system, CancellationToken cancellationToken) => system switch
    {
        "backend" => await DatabaseAnswersAsync(cancellationToken),
        _ => null,
    };

    private async Task<bool> DatabaseAnswersAsync(CancellationToken cancellationToken)
    {
        try
        {
            return await dbContext.Database.CanConnectAsync(cancellationToken);
        }
        catch (System.Exception)
        {
            return false;
        }
    }
}
