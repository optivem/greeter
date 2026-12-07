using SystemTests.Latest.Base;
using Xunit;

namespace SystemTests.Latest.SmokeTests.External;

public class JsonPlaceholderSmokeTest : BaseScenarioDslTest
{
    [Fact]
    public async Task ShouldBeAbleToGoToJsonPlaceholder()
    {
        await Scenario().Assume().JsonPlaceholder().ShouldBeRunning();
    }
}
