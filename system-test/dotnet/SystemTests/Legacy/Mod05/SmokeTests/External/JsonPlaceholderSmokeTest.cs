using Common;
using SystemTests.Legacy.Mod05.Base;
using Shouldly;
using Xunit;

namespace SystemTests.Legacy.Mod05.SmokeTests.External;

public class JsonPlaceholderSmokeTest : BaseDriverTest
{
    public override async Task InitializeAsync()
    {
        await base.InitializeAsync();
        SetUpExternalDrivers();
    }

    [Fact]
    public async Task ShouldBeAbleToGoToJsonPlaceholder()
    {
        var result = await _jsonPlaceholderDriver!.GoToJsonPlaceholderAsync();
        result.ShouldBeSuccess();
    }
}
