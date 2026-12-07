using Common;
using Dsl.Core.UseCase;
using Driver.Port.Dtos;
using Driver.Port.External.JsonPlaceholder.Dtos;
using SystemTests.Legacy.Mod06.E2eTests.Base;
using Optivem.Testing;
using Shouldly;
using Xunit;

namespace SystemTests.Legacy.Mod06.E2eTests;

public class GreetUserPositiveTest : BaseE2eTest
{
    [Theory]
    [ChannelData(ChannelType.UI, ChannelType.API)]
    public async Task ShouldGreetUser(Channel channel)
    {
        await SetChannelAsync(channel);

        var getUserResult = await _jsonPlaceholderDriver!.GetUserAsync(new GetUserRequest { UserId = "1" });
        getUserResult.ShouldBeSuccess();
        var name = getUserResult.Value!.Name;

        var greetResult = await _myGreeterDriver!.GreetAsync(new GreetRequest { UserId = "1" });

        greetResult.ShouldBeSuccess();
        greetResult.Value!.Message.ShouldBe($"Hello, {name}!");
    }
}
