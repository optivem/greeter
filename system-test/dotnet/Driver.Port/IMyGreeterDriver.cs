using Common;
using Driver.Port.Dtos;
using Driver.Port.Dtos.Error;

namespace Driver.Port;

public interface IMyGreeterDriver : IAsyncDisposable
{
    Task<Result<GoToMyGreeterResponse, SystemError>> GoToMyGreeterAsync(GoToMyGreeterRequest request);

    // optivem-sample:begin
    /// <summary>Greets the user with this id: "Hello, &lt;name&gt;!", the name being what JSONPlaceholder has for the id.</summary>
    Task<Result<GreetResponse, SystemError>> GreetAsync(GreetRequest request);
    // optivem-sample:end
}
