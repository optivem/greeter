using SystemTests.Legacy.Mod07.Base;
using Xunit;

namespace SystemTests.Legacy.Mod07.SmokeTests.External;

public class JsonPlaceholderSmokeTest : BaseUseCaseDslTest
{
    [Fact]
    public async Task ShouldBeAbleToGoToJsonPlaceholder()
    {
        (await _app.JsonPlaceholder().GoToJsonPlaceholder()
            .Execute())
            .ShouldSucceed();
    }
}
