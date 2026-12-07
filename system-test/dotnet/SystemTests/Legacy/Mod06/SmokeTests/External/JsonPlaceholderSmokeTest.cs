using Common;
using SystemTests.Legacy.Mod06.Base;
using Shouldly;
using Xunit;

namespace SystemTests.Legacy.Mod06.SmokeTests.External;

public class JsonPlaceholderSmokeTest : BaseChannelDriverTest
{
    [Fact]
    public async Task ShouldBeAbleToGoToJsonPlaceholder()
    {
        var result = await _jsonPlaceholderDriver!.GoToJsonPlaceholderAsync();
        result.ShouldBeSuccess();
    }
}
