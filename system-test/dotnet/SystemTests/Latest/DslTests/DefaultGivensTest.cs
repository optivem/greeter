using System.Reflection;
using Common;
using Driver.Port;
using Driver.Port.Dtos;
using Driver.Port.Dtos.Error;
using Driver.Port.External.JsonPlaceholder;
using Driver.Port.External.JsonPlaceholder.Dtos;
using Dsl.Core;
using Dsl.Core.External.JsonPlaceholder;
using Dsl.Core.Scenario;
using Dsl.Core.Shared;
using Dsl.Core.UseCase;
using Dsl.Port;

namespace SystemTests.Latest.DslTests;

// Runs without Docker: the DSL is wired to recording fake drivers.
public class DefaultGivensTest
{
    [Theory]
    [ChannelData(ChannelType.API)]
    public async Task GreetWithoutDeclaredUserShouldCreateDefaultUserExactlyOnce(Channel channel)
    {
        var jsonPlaceholder = new RecordingJsonPlaceholderDriver();
        await using var app = CreateApp(jsonPlaceholder, new FakeMyGreeterDriver());

        await new ScenarioDsl(channel, app)
            .When().Greet()
            .Then().ShouldSucceed();

        var call = Assert.Single(jsonPlaceholder.UserCalls);
        Assert.Equal(("1", "Leanne Graham"), (call.UserId, call.Name));
    }

    [Theory]
    [ChannelData(ChannelType.API)]
    public async Task DeclaredUserShouldReplaceTheDefaultUser(Channel channel)
    {
        var jsonPlaceholder = new RecordingJsonPlaceholderDriver();
        await using var app = CreateApp(jsonPlaceholder, new FakeMyGreeterDriver());

        await new ScenarioDsl(channel, app)
            .Given().User().WithId("2").WithName("Ervin Howell")
            .When().Greet().WithUserId("2")
            .Then().ShouldSucceed();

        var call = Assert.Single(jsonPlaceholder.UserCalls);
        Assert.Equal(("2", "Ervin Howell"), (call.UserId, call.Name));
    }

    private static UseCaseDsl CreateApp(IJsonPlaceholderDriver jsonPlaceholder, IMyGreeterDriver myGreeter)
    {
        var configuration = new Configuration("http://ui", "http://api", "http://jsonplaceholder",
            ExternalSystemMode.Stub, ChannelMode.Static);
        var app = new UseCaseDsl(configuration);

        var context = (UseCaseContext)Field("_context").GetValue(app)!;
        Field("_jsonPlaceholder").SetValue(app, new JsonPlaceholderDsl(jsonPlaceholder, context));

        var myGreeters = (Dictionary<string, MyGreeterDsl>)Field("_myGreeters").GetValue(app)!;
        myGreeters["API"] = MyGreeterDsl.CreateAsync(myGreeter, context).Result;
        return app;
    }

    private static FieldInfo Field(string name) =>
        typeof(UseCaseDsl).GetField(name, BindingFlags.Instance | BindingFlags.NonPublic)!;

    private sealed class RecordingJsonPlaceholderDriver : IJsonPlaceholderDriver
    {
        public List<ReturnsUserRequest> UserCalls { get; } = new();

        public Task<Result<VoidValue, JsonPlaceholderErrorResponse>> GoToJsonPlaceholderAsync() => Ok();

        public Task<Result<GetUserResponse, JsonPlaceholderErrorResponse>> GetUserAsync(GetUserRequest request) =>
            throw new NotSupportedException();

        public Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsUserAsync(ReturnsUserRequest request)
        {
            UserCalls.Add(request);
            return Ok();
        }

        public Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsUserNotFoundAsync(ReturnsUserNotFoundRequest request) => Ok();

        public Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsUnavailableAsync() => Ok();

        public Task<Result<VoidValue, JsonPlaceholderErrorResponse>> ReturnsSlowAsync() => Ok();

        private static Task<Result<VoidValue, JsonPlaceholderErrorResponse>> Ok() =>
            Task.FromResult(Result<VoidValue, JsonPlaceholderErrorResponse>.Success(VoidValue.Empty));

        public void Dispose() { }
        public ValueTask DisposeAsync() => ValueTask.CompletedTask;
    }

    private sealed class FakeMyGreeterDriver : IMyGreeterDriver
    {
        public Task<Result<GoToMyGreeterResponse, SystemError>> GoToMyGreeterAsync(GoToMyGreeterRequest request) =>
            throw new NotSupportedException();

        public Task<Result<GreetResponse, SystemError>> GreetAsync(GreetRequest request) =>
            Task.FromResult(Result<GreetResponse, SystemError>.Success(new GreetResponse { Message = "Hello, Test!" }));

        public ValueTask DisposeAsync() => ValueTask.CompletedTask;
    }
}
