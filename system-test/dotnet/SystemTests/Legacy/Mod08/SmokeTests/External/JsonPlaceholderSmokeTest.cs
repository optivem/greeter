using SystemTests.Legacy.Mod08.Base;
using Xunit;

namespace SystemTests.Legacy.Mod08.SmokeTests.External;

public class JsonPlaceholderSmokeTest : BaseScenarioDslTest
{
    [Fact]
    public async Task ShouldBeAbleToGoToJsonPlaceholder()
    {
        await Scenario().Assume().JsonPlaceholder().ShouldBeRunning();
    }
}
