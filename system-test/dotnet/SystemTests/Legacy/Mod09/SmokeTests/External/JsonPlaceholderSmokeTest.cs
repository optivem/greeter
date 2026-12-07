using SystemTests.Legacy.Mod09.Base;
using Xunit;

namespace SystemTests.Legacy.Mod09.SmokeTests.External;

public class JsonPlaceholderSmokeTest : BaseScenarioDslTest
{
    [Fact]
    public async Task ShouldBeAbleToGoToJsonPlaceholder()
    {
        await Scenario().Assume().JsonPlaceholder().ShouldBeRunning();
    }
}
