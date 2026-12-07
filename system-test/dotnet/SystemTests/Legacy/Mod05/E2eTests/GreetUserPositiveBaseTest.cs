using Common;
using Driver.Port.Dtos;
using Driver.Port.External.JsonPlaceholder.Dtos;
using SystemTests.Legacy.Mod05.E2eTests.Base;
using Shouldly;
using Xunit;

namespace SystemTests.Legacy.Mod05.E2eTests;

public abstract class GreetUserPositiveBaseTest : BaseE2eTest
{
    [Fact]
    public async Task ShouldGreetUser()
    {
        // GivenStage
        var getUserResult = await _jsonPlaceholderDriver!.GetUserAsync(new GetUserRequest { UserId = "1" });
        getUserResult.ShouldBeSuccess();
        var name = getUserResult.Value!.Name;

        // WhenStage
        var greetResult = await _myGreeterDriver!.GreetAsync(new GreetRequest { UserId = "1" });

        // ThenStage
        greetResult.ShouldBeSuccess();
        greetResult.Value!.Message.ShouldBe($"Hello, {name}!");
    }
}
